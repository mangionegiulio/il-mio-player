package com.gmusic.app

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder
import java.net.URLEncoder
import java.security.SecureRandom
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Embedded loopback-only HTTP/1.1 streaming server for SAF content:// audio URIs and cached covers.
 * Supports full HTTP byte-range seeking (206 Partial Content) for instant WebView <audio> playback.
 */
object GMusicLocalStreamServer {
    private const val CHUNK_SIZE = 64 * 1024

    private val running = AtomicBoolean(false)
    private var serverSocket: ServerSocket? = null
    private var acceptThread: Thread? = null
    private var pool: ExecutorService? = null
    private var appContext: Context? = null

    @Volatile
    var port: Int = 0
        private set

    val sessionToken: String = ByteArray(16).apply { SecureRandom().nextBytes(this) }
        .joinToString("") { "%02x".format(it) }

    @Synchronized
    fun ensureStarted(context: Context): Int {
        appContext = context.applicationContext
        if (running.get() && port > 0 && serverSocket?.isClosed == false) {
            return port
        }
        stop()
        val socket = ServerSocket(0, 64, InetAddress.getLoopbackAddress())
        serverSocket = socket
        port = socket.localPort
        running.set(true)
        val executor = Executors.newCachedThreadPool()
        pool = executor
        val t = Thread({
            while (running.get()) {
                try {
                    val client = socket.accept()
                    executor.execute { handleClient(client) }
                } catch (_: Throwable) {
                    if (!running.get()) break
                }
            }
        }, "GMusicLocalStreamServer")
        t.isDaemon = true
        t.start()
        acceptThread = t
        return port
    }

    @Synchronized
    fun stop() {
        running.set(false)
        port = 0
        try { serverSocket?.close() } catch (_: Throwable) {}
        serverSocket = null
        try { acceptThread?.interrupt() } catch (_: Throwable) {}
        acceptThread = null
        try { pool?.shutdownNow() } catch (_: Throwable) {}
        pool = null
    }

    fun buildAudioStreamUrl(context: Context, contentUri: String): String {
        val activePort = ensureStarted(context)
        val encodedUri = URLEncoder.encode(contentUri, "UTF-8")
        return "http://127.0.0.1:$activePort/stream?token=$sessionToken&uri=$encodedUri"
    }

    fun buildCoverUrl(context: Context, fileName: String): String {
        val activePort = ensureStarted(context)
        val encodedName = URLEncoder.encode(fileName, "UTF-8")
        return "http://127.0.0.1:$activePort/cover?token=$sessionToken&file=$encodedName"
    }

    fun getCoversDir(context: Context): File {
        val dir = File(context.cacheDir, "gmusic_covers")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun handleClient(socket: Socket) {
        socket.use { sock ->
            try {
                sock.soTimeout = 30000
                val input = BufferedInputStream(sock.getInputStream())
                val output = BufferedOutputStream(sock.getOutputStream())
                val requestText = readHeaderBlock(input) ?: return
                val lines = requestText.split("\r\n")
                if (lines.isEmpty()) return
                val parts = lines[0].split(" ")
                if (parts.size < 2) return
                val method = parts[0].uppercase(Locale.US)
                val target = parts[1]

                if (method == "OPTIONS") {
                    sendHeaders(output, 204, "No Content", mapOf(
                        "Access-Control-Allow-Origin" to "*",
                        "Access-Control-Allow-Methods" to "GET, HEAD, OPTIONS",
                        "Access-Control-Allow-Headers" to "Range, Content-Type",
                        "Connection" to "close"
                    ))
                    output.flush()
                    return
                }

                if (method != "GET" && method != "HEAD") {
                    sendSimpleError(output, 405, "Method Not Allowed")
                    return
                }

                val qIndex = target.indexOf('?')
                val path = if (qIndex >= 0) target.substring(0, qIndex) else target
                val query = if (qIndex >= 0) target.substring(qIndex + 1) else ""
                val params = parseQuery(query)

                if (params["token"] != sessionToken) {
                    sendSimpleError(output, 403, "Forbidden")
                    return
                }

                val headers = HashMap<String, String>()
                for (i in 1 until lines.size) {
                    val colon = lines[i].indexOf(':')
                    if (colon > 0) {
                        val k = lines[i].substring(0, colon).trim().lowercase(Locale.US)
                        val v = lines[i].substring(colon + 1).trim()
                        headers[k] = v
                    }
                }

                when (path) {
                    "/cover" -> serveCover(output, params["file"], method == "HEAD")
                    "/stream" -> serveAudio(output, params["uri"], headers["range"], method == "HEAD")
                    else -> sendSimpleError(output, 404, "Not Found")
                }
            } catch (_: Throwable) {
                // Client disconnected mid-stream (normal during fast track skipping)
            }
        }
    }

    private fun serveCover(output: BufferedOutputStream, fileNameRaw: String?, headOnly: Boolean) {
        val ctx = appContext ?: return sendSimpleError(output, 500, "No Context")
        val safeName = (fileNameRaw ?: "").replace("..", "").replace("/", "").replace("\\", "")
        if (safeName.isEmpty()) {
            sendSimpleError(output, 400, "Bad Cover")
            return
        }
        val file = File(getCoversDir(ctx), safeName)
        if (!file.exists() || !file.isFile) {
            sendSimpleError(output, 404, "Cover Not Found")
            return
        }
        val length = file.length()
        val mime = if (safeName.endsWith(".png", true)) "image/png" else "image/jpeg"
        sendHeaders(output, 200, "OK", mapOf(
            "Content-Type" to mime,
            "Content-Length" to length.toString(),
            "Cache-Control" to "public, max-age=86400",
            "Access-Control-Allow-Origin" to "*",
            "Connection" to "close"
        ))
        if (!headOnly) {
            FileInputStream(file).use { fis ->
                copyFixed(fis, output, length)
            }
        }
        output.flush()
    }

    private fun serveAudio(
        output: BufferedOutputStream,
        uriStr: String?,
        rangeHeader: String?,
        headOnly: Boolean
    ) {
        val ctx = appContext ?: return sendSimpleError(output, 500, "No Context")
        if (uriStr.isNullOrBlank()) {
            sendSimpleError(output, 400, "Missing URI")
            return
        }
        val uri = Uri.parse(uriStr)
        val afd = try {
            ctx.contentResolver.openAssetFileDescriptor(uri, "r")
        } catch (_: Throwable) {
            null
        } ?: run {
            sendSimpleError(output, 404, "Audio Not Found")
            return
        }

        afd.use { descriptor ->
            val totalLength = descriptor.length
            val mime = resolveMimeType(ctx, uri)

            if (totalLength > 0 && !rangeHeader.isNullOrBlank() && rangeHeader.startsWith("bytes=", true)) {
                val spec = rangeHeader.substring(6).trim()
                val dash = spec.indexOf('-')
                if (dash >= 0) {
                    val startPart = spec.substring(0, dash).trim()
                    val endPart = spec.substring(dash + 1).trim()
                    var start = if (startPart.isEmpty()) 0L else (startPart.toLongOrNull() ?: 0L)
                    var end = if (endPart.isEmpty()) totalLength - 1 else (endPart.toLongOrNull() ?: (totalLength - 1))
                    if (startPart.isEmpty() && endPart.isNotEmpty()) {
                        val suffixLen = endPart.toLongOrNull() ?: 0L
                        start = (totalLength - suffixLen).coerceAtLeast(0L)
                        end = totalLength - 1
                    }
                    if (start < 0) start = 0
                    if (end >= totalLength) end = totalLength - 1

                    if (start > end || start >= totalLength) {
                        sendHeaders(output, 416, "Range Not Satisfiable", mapOf(
                            "Content-Range" to "bytes */$totalLength",
                            "Access-Control-Allow-Origin" to "*",
                            "Connection" to "close"
                        ))
                        output.flush()
                        return
                    }

                    val contentLength = (end - start) + 1
                    sendHeaders(output, 206, "Partial Content", mapOf(
                        "Content-Type" to mime,
                        "Content-Length" to contentLength.toString(),
                        "Content-Range" to "bytes $start-$end/$totalLength",
                        "Accept-Ranges" to "bytes",
                        "Cache-Control" to "no-store",
                        "Access-Control-Allow-Origin" to "*",
                        "Connection" to "close"
                    ))
                    if (!headOnly) {
                        descriptor.createInputStream().use { stream ->
                            skipFully(stream, start)
                            copyFixed(stream, output, contentLength)
                        }
                    }
                    output.flush()
                    return
                }
            }

            val headers = linkedMapOf(
                "Content-Type" to mime,
                "Accept-Ranges" to "bytes",
                "Cache-Control" to "no-store",
                "Access-Control-Allow-Origin" to "*",
                "Connection" to "close"
            )
            if (totalLength >= 0) {
                headers["Content-Length"] = totalLength.toString()
            }
            sendHeaders(output, 200, "OK", headers)
            if (!headOnly) {
                descriptor.createInputStream().use { stream ->
                    if (totalLength >= 0) copyFixed(stream, output, totalLength)
                    else stream.copyTo(output, CHUNK_SIZE)
                }
            }
            output.flush()
        }
    }

    private fun resolveMimeType(ctx: Context, uri: Uri): String {
        val resolved = try { ctx.contentResolver.getType(uri) } catch (_: Throwable) { null }
        if (!resolved.isNullOrBlank() && resolved != "application/octet-stream") {
            return resolved
        }
        val ext = MimeTypeMap.getFileExtensionFromUrl(uri.toString()).lowercase(Locale.US)
        return when (ext) {
            "mp3" -> "audio/mpeg"
            "m4a", "mp4", "m4b" -> "audio/mp4"
            "aac" -> "audio/aac"
            "flac" -> "audio/flac"
            "wav" -> "audio/wav"
            "ogg", "opus" -> "audio/ogg"
            "webm" -> "audio/webm"
            else -> "audio/mpeg"
        }
    }

    private fun readHeaderBlock(input: InputStream): String? {
        val buf = ByteArrayOutputStream()
        var state = 0
        while (buf.size() < 32768) {
            val b = input.read()
            if (b == -1) return null
            buf.write(b)
            state = when {
                (state == 0 || state == 2) && b == '\r'.code -> state + 1
                state == 1 && b == '\n'.code -> 2
                state == 3 && b == '\n'.code -> 4
                else -> 0
            }
            if (state == 4) break
        }
        return buf.toString("ISO_8859_1")
    }

    private fun parseQuery(query: String): Map<String, String> {
        val out = HashMap<String, String>()
        if (query.isEmpty()) return out
        for (pair in query.split("&")) {
            val eq = pair.indexOf('=')
            if (eq > 0) {
                val k = URLDecoder.decode(pair.substring(0, eq), "UTF-8")
                val v = URLDecoder.decode(pair.substring(eq + 1), "UTF-8")
                out[k] = v
            }
        }
        return out
    }

    private fun sendHeaders(
        output: BufferedOutputStream,
        code: Int,
        reason: String,
        headers: Map<String, String>
    ) {
        val sb = StringBuilder()
        sb.append("HTTP/1.1 ").append(code).append(' ').append(reason).append("\r\n")
        for ((k, v) in headers) {
            sb.append(k).append(": ").append(v).append("\r\n")
        }
        sb.append("\r\n")
        output.write(sb.toString().toByteArray(Charsets.ISO_8859_1))
    }

    private fun sendSimpleError(output: BufferedOutputStream, code: Int, reason: String) {
        sendHeaders(output, code, reason, mapOf(
            "Content-Length" to "0",
            "Access-Control-Allow-Origin" to "*",
            "Connection" to "close"
        ))
        output.flush()
    }

    private fun skipFully(input: InputStream, bytesToSkip: Long) {
        var remaining = bytesToSkip
        val scratch = ByteArray(8192)
        while (remaining > 0) {
            val skipped = input.skip(remaining)
            if (skipped > 0) {
                remaining -= skipped
            } else {
                val read = input.read(scratch, 0, minOf(remaining, scratch.size.toLong()).toInt())
                if (read < 0) break
                remaining -= read
            }
        }
    }

    private fun copyFixed(input: InputStream, output: BufferedOutputStream, totalBytes: Long) {
        val buf = ByteArray(CHUNK_SIZE)
        var remaining = totalBytes
        while (remaining > 0) {
            val toRead = minOf(remaining, buf.size.toLong()).toInt()
            val n = input.read(buf, 0, toRead)
            if (n <= 0) break
            output.write(buf, 0, n)
            remaining -= n
        }
    }
}
