package com.gmusic.app

import android.app.Activity
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Base64
import androidx.browser.customtabs.CustomTabsIntent
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.ServerSocket
import java.net.Socket
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

@CapacitorPlugin(name = "GMusicGoogleAuth")
class GMusicGoogleAuthPlugin : Plugin() {

    companion object {
        private const val DRIVE_SCOPE = "https://www.googleapis.com/auth/drive.readonly"
        private const val REDIRECT_URI = "com.gmusic.app:/oauth2redirect"
        const val LOOPBACK_PORT = 48271
        const val LOOPBACK_REDIRECT_URI = "http://localhost:$LOOPBACK_PORT/oauth2callback"
        private const val CUSTOM_SCHEME_DONE_URI = "com.gmusic.app://oauth2redirect#done=1"

        private val mainHandler = Handler(Looper.getMainLooper())
        private val resumeCheckRunnable = Runnable { settlePendingAfterResume() }

        @Volatile
        private var pendingCustomTabCall: PluginCall? = null
        @Volatile
        private var pendingCodeVerifier: String? = null
        @Volatile
        private var pendingClientId: String? = null

        @Volatile
        private var pendingWebLoopbackCall: PluginCall? = null
        @Volatile
        private var loopbackServerSocket: ServerSocket? = null
        private val loopbackRunning = AtomicBoolean(false)
        @Volatile
        private var customTabDoneRedirectSeen = false

        fun onActivityResumed() {
            mainHandler.removeCallbacks(resumeCheckRunnable)
            if (pendingWebLoopbackCall != null || pendingCustomTabCall != null) {
                mainHandler.postDelayed(resumeCheckRunnable, 1200L)
            }
        }

        @Synchronized
        private fun consumeWebLoopbackCall(): PluginCall? {
            val c = pendingWebLoopbackCall
            pendingWebLoopbackCall = null
            if (c != null) {
                mainHandler.removeCallbacks(resumeCheckRunnable)
            }
            return c
        }

        private fun resolveWebLoopbackParams(params: Map<String, String>, source: String) {
            val activeCall = consumeWebLoopbackCall() ?: return
            customTabDoneRedirectSeen = false
            stopLoopbackServer()
            val accessToken = params["access_token"]
            val expiresIn = params["expires_in"]?.toIntOrNull() ?: 3500
            val err = params["error_description"] ?: params["error"]
            if (!accessToken.isNullOrBlank()) {
                activeCall.resolve(
                    JSObject()
                        .put("accessToken", accessToken)
                        .put("expiresIn", expiresIn)
                        .put("method", source)
                )
            } else {
                activeCall.resolve(
                    JSObject()
                        .put("error", err ?: "oauth_denied")
                        .put("method", source)
                )
            }
        }

        private fun settlePendingAfterResume() {
            pendingCustomTabCall?.let { call ->
                pendingCustomTabCall = null
                pendingCodeVerifier = null
                pendingClientId = null
                call.resolve(
                    JSObject()
                        .put("cancelled", true)
                        .put("error", "custom_tab_closed")
                )
            }
            val loopCall = consumeWebLoopbackCall()
            if (loopCall != null) {
                val msg = if (customTabDoneRedirectSeen) "loopback_no_token" else "custom_tab_closed"
                customTabDoneRedirectSeen = false
                stopLoopbackServer()
                loopCall.resolve(
                    JSObject()
                        .put("cancelled", msg == "custom_tab_closed")
                        .put("error", msg)
                        .put("method", "web_loopback")
                )
            }
        }

        @Synchronized
        private fun stopLoopbackServer() {
            loopbackRunning.set(false)
            try {
                loopbackServerSocket?.close()
            } catch (_: Throwable) {
            }
            loopbackServerSocket = null
        }

        fun handleOAuthRedirect(uri: Uri?) {
            if (uri == null) return
            val frag = uri.fragment ?: ""
            val query = uri.encodedQuery ?: ""
            val combinedRaw = listOf(frag, query).filter { it.isNotBlank() }.joinToString("&")
            val combinedParams = parseUrlParams(combinedRaw)

            if (pendingWebLoopbackCall != null) {
                if (combinedParams.containsKey("access_token") || combinedParams.containsKey("error")) {
                    resolveWebLoopbackParams(combinedParams, "web_loopback_deeplink")
                    return
                }
                if (frag.contains("done=1")) {
                    customTabDoneRedirectSeen = true
                    return
                }
            }

            if (frag.contains("done=1")) {
                customTabDoneRedirectSeen = true
                return
            }

            val call = pendingCustomTabCall ?: return
            val clientId = pendingClientId ?: ""
            val verifier = pendingCodeVerifier ?: ""
            pendingCustomTabCall = null
            pendingCodeVerifier = null
            pendingClientId = null

            val err = uri.getQueryParameter("error")
            if (!err.isNullOrBlank()) {
                call.reject("Accesso Google negato: $err")
                return
            }

            val code = uri.getQueryParameter("code")
            if (!code.isNullOrBlank() && clientId.isNotBlank() && verifier.isNotBlank()) {
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val tokenObj = exchangeCodeForToken(code, clientId, verifier)
                        if (tokenObj != null && tokenObj.has("access_token")) {
                            call.resolve(
                                JSObject()
                                    .put("accessToken", tokenObj.getString("access_token"))
                                    .put("expiresIn", tokenObj.optInt("expires_in", 3500))
                                    .put("method", "custom_tab")
                            )
                        } else {
                            call.reject(tokenObj?.optString("error_description") ?: "Token exchange fallito")
                        }
                    } catch (t: Throwable) {
                        call.reject("Errore scambio token: ${t.message}")
                    }
                }
                return
            }

            val accessToken = combinedParams["access_token"]
            if (!accessToken.isNullOrBlank()) {
                val expires = combinedParams["expires_in"]?.toIntOrNull() ?: 3500
                call.resolve(
                    JSObject()
                        .put("accessToken", accessToken)
                        .put("expiresIn", expires)
                        .put("method", "custom_tab_implicit")
                )
            } else {
                call.reject("Risposta OAuth priva di token")
            }
        }

        private fun exchangeCodeForToken(code: String, clientId: String, verifier: String): JSONObject? {
            val body = listOf(
                "client_id" to clientId,
                "code" to code,
                "code_verifier" to verifier,
                "grant_type" to "authorization_code",
                "redirect_uri" to REDIRECT_URI
            ).joinToString("&") { (k, v) ->
                "${URLEncoder.encode(k, "UTF-8")}=${URLEncoder.encode(v, "UTF-8")}"
            }

            val conn = (URL("https://oauth2.googleapis.com/token").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 10000
                readTimeout = 10000
                setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            }
            return try {
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(body) }
                val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
                val txt = stream?.bufferedReader()?.readText() ?: "{}"
                JSONObject(txt)
            } finally {
                conn.disconnect()
            }
        }

        private fun parseUrlParams(raw: String): Map<String, String> {
            val out = HashMap<String, String>()
            if (raw.isBlank()) return out
            for (part in raw.split("&")) {
                val eq = part.indexOf('=')
                if (eq > 0) {
                    val k = Uri.decode(part.substring(0, eq).trim())
                    val v = Uri.decode(part.substring(eq + 1).trim())
                    if (k.isNotEmpty() && v.isNotEmpty()) {
                        out[k] = v
                    }
                }
            }
            return out
        }
    }

    @PluginMethod
    fun getAppSignatureSha1(call: PluginCall) {
        try {
            val pkgName = context.packageName
            val pm = context.packageManager
            @Suppress("DEPRECATION")
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = pm.getPackageInfo(pkgName, PackageManager.GET_SIGNING_CERTIFICATES)
                val si = info.signingInfo
                if (si == null) emptyArray()
                else if (si.hasMultipleSigners()) si.apkContentsSigners
                else si.signingCertificateHistory
            } else {
                val info = pm.getPackageInfo(pkgName, PackageManager.GET_SIGNATURES)
                info.signatures ?: emptyArray()
            }

            val firstSig = signatures.firstOrNull()?.toByteArray()
            val sha1 = if (firstSig != null) fingerprint(firstSig, "SHA-1") else ""
            val sha256 = if (firstSig != null) fingerprint(firstSig, "SHA-256") else ""
            call.resolve(
                JSObject()
                    .put("packageName", pkgName)
                    .put("sha1", sha1)
                    .put("sha256", sha256)
                    .put("loopbackRedirectUri", LOOPBACK_REDIRECT_URI)
            )
        } catch (t: Throwable) {
            call.reject("Impossibile leggere SHA-1: ${t.message}")
        }
    }

    @PluginMethod
    fun authorizeDrive(call: PluginCall) {
        val act = activity
        if (act == null) {
            call.reject("Activity non disponibile")
            return
        }
        val interactive = call.getBoolean("interactive", true) ?: true

        try {
            val authRequest = AuthorizationRequest.builder()
                .setRequestedScopes(listOf(Scope(DRIVE_SCOPE)))
                .build()

            val client = Identity.getAuthorizationClient(act)
            client.authorize(authRequest)
                .addOnSuccessListener { authResult ->
                    val token = authResult.accessToken
                    if (!token.isNullOrBlank()) {
                        call.resolve(
                            JSObject()
                                .put("accessToken", token)
                                .put("expiresIn", 3500)
                                .put("method", "native_gms")
                        )
                        return@addOnSuccessListener
                    }

                    if (authResult.hasResolution() && interactive && act is MainActivity) {
                        val pendingIntent = authResult.pendingIntent
                        if (pendingIntent == null) {
                            call.resolve(
                                JSObject()
                                    .put("needsSha1Setup", true)
                                    .put("error", "missing_pending_intent")
                            )
                            return@addOnSuccessListener
                        }
                        act.launchIntentSender(pendingIntent.intentSender) { result ->
                            var parsedErrCode = -1
                            var parsedErrMsg: String? = null
                            try {
                                val resolved = Identity.getAuthorizationClient(act)
                                    .getAuthorizationResultFromIntent(result.data)
                                val resolvedToken = resolved.accessToken
                                if (result.resultCode == Activity.RESULT_OK && !resolvedToken.isNullOrBlank()) {
                                    call.resolve(
                                        JSObject()
                                            .put("accessToken", resolvedToken)
                                            .put("expiresIn", 3500)
                                            .put("method", "native_gms")
                                    )
                                    return@launchIntentSender
                                }
                            } catch (t: Throwable) {
                                parsedErrCode = (t as? ApiException)?.statusCode ?: -1
                                parsedErrMsg = t.message
                            }

                            val shaMismatch = parsedErrCode == 10 || result.resultCode == Activity.RESULT_CANCELED
                            call.resolve(
                                JSObject()
                                    .put("resultCode", result.resultCode)
                                    .put("errorCode", parsedErrCode)
                                    .put("needsSha1Setup", shaMismatch)
                                    .put("cancelled", result.resultCode == Activity.RESULT_CANCELED && parsedErrCode == -1)
                                    .put("error", parsedErrMsg ?: "gms_result_${result.resultCode}")
                            )
                        }
                    } else {
                        call.resolve(
                            JSObject()
                                .put("needsInteraction", true)
                                .put("error", "interaction_required")
                        )
                    }
                }
                .addOnFailureListener { exc ->
                    val code = (exc as? ApiException)?.statusCode ?: -1
                    call.resolve(
                        JSObject()
                            .put("needsSha1Setup", true)
                            .put("errorCode", code)
                            .put("error", exc.message ?: "gms_auth_failed")
                    )
                }
        } catch (t: Throwable) {
            call.resolve(
                JSObject()
                    .put("needsSha1Setup", true)
                    .put("error", t.message ?: "exception")
            )
        }
    }

    @PluginMethod
    fun authorizeDriveWebLoopback(call: PluginCall) {
        val act = activity
        val clientId = call.getString("clientId")?.trim() ?: ""
        if (act == null) {
            call.reject("Activity non disponibile")
            return
        }
        if (clientId.isBlank()) {
            call.reject("Inserisci un Google Client ID valido")
            return
        }

        mainHandler.removeCallbacks(resumeCheckRunnable)
        consumeWebLoopbackCall()?.resolve(
            JSObject().put("cancelled", true).put("error", "superseded").put("method", "web_loopback")
        )
        pendingWebLoopbackCall = call
        customTabDoneRedirectSeen = false
        stopLoopbackServer()

        val socketScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            // Dual-stack wildcard ServerSocket so Chrome on Android can reach localhost via IPv4 127.0.0.1 or IPv6 ::1
            val server = ServerSocket(LOOPBACK_PORT).apply {
                reuseAddress = true
                soTimeout = 180000
            }
            loopbackServerSocket = server
            loopbackRunning.set(true)

            socketScope.launch {
                try {
                    while (loopbackRunning.get() && !server.isClosed) {
                        val sock = server.accept()
                        if (sock.inetAddress?.isLoopbackAddress != true) {
                            try { sock.close() } catch (_: Throwable) {}
                            continue
                        }
                        socketScope.launch {
                            handleLoopbackSocket(sock)
                        }
                    }
                } catch (_: Throwable) {
                    // Socket closed cleanly after token delivery or timeout
                }
            }
        } catch (t: Throwable) {
            pendingWebLoopbackCall = null
            stopLoopbackServer()
            call.reject("Impossibile avviare callback locale ($LOOPBACK_PORT): ${t.message}")
            return
        }

        val authUri = Uri.parse("https://accounts.google.com/o/oauth2/v2/auth").buildUpon()
            .appendQueryParameter("client_id", clientId)
            .appendQueryParameter("redirect_uri", LOOPBACK_REDIRECT_URI)
            .appendQueryParameter("response_type", "token")
            .appendQueryParameter("scope", DRIVE_SCOPE)
            .appendQueryParameter("include_granted_scopes", "true")
            .appendQueryParameter("prompt", "select_account")
            .build()

        act.runOnUiThread {
            try {
                val customTabs = CustomTabsIntent.Builder().setShowTitle(true).build()
                customTabs.launchUrl(act, authUri)
            } catch (t: Throwable) {
                val prev = consumeWebLoopbackCall()
                stopLoopbackServer()
                prev?.reject("Impossibile aprire Chrome Custom Tab: ${t.message}")
            }
        }
    }

    private fun handleLoopbackSocket(sock: Socket) {
        sock.use { client ->
            try {
                client.soTimeout = 15000
                val inp = BufferedInputStream(client.getInputStream())
                val out = BufferedOutputStream(client.getOutputStream())
                val rawReq = readHttpRequest(inp) ?: return
                val method = rawReq.method
                val target = rawReq.target
                val qIdx = target.indexOf('?')
                val path = if (qIdx >= 0) target.substring(0, qIdx) else target
                val query = if (qIdx >= 0) target.substring(qIdx + 1) else ""

                if (method == "OPTIONS") {
                    writeHttpResponse(out, 204, "No Content", "text/plain", ByteArray(0))
                    return
                }

                if (path == "/oauth2done") {
                    val payload = rawReq.body.ifBlank { query }
                    val params = parseUrlParams(payload)
                    writeHttpResponse(
                        out, 200, "OK",
                        "application/json; charset=utf-8",
                        "{\"ok\":true}".toByteArray(Charsets.UTF_8)
                    )
                    resolveWebLoopbackParams(params, "web_loopback")
                    return
                }

                if (path == "/oauth2callback") {
                    val html = buildLoopbackCallbackHtml()
                    writeHttpResponse(
                        out, 200, "OK",
                        "text/html; charset=utf-8",
                        html.toByteArray(Charsets.UTF_8)
                    )
                    return
                }

                writeHttpResponse(out, 404, "Not Found", "text/plain", "Not Found".toByteArray(Charsets.UTF_8))
            } catch (_: Throwable) {
            }
        }
    }

    private data class SimpleHttpReq(val method: String, val target: String, val body: String)

    private fun readHttpRequest(inp: BufferedInputStream): SimpleHttpReq? {
        val headerBuf = ByteArrayOutputStream()
        var state = 0
        while (headerBuf.size() < 32768) {
            val b = inp.read()
            if (b == -1) return null
            headerBuf.write(b)
            state = when {
                (state == 0 || state == 2) && b == '\r'.code -> state + 1
                state == 1 && b == '\n'.code -> 2
                state == 3 && b == '\n'.code -> 4
                else -> 0
            }
            if (state == 4) break
        }
        val lines = headerBuf.toString("ISO_8859_1").split("\r\n")
        if (lines.isEmpty()) return null
        val first = lines[0].split(" ")
        if (first.size < 2) return null
        var contentLen = 0
        for (i in 1 until lines.size) {
            val colon = lines[i].indexOf(':')
            if (colon > 0 && lines[i].substring(0, colon).trim().equals("content-length", true)) {
                contentLen = lines[i].substring(colon + 1).trim().toIntOrNull() ?: 0
            }
        }
        val bodyBytes = if (contentLen in 1..65536) {
            val arr = ByteArray(contentLen)
            var off = 0
            while (off < contentLen) {
                val n = inp.read(arr, off, contentLen - off)
                if (n <= 0) break
                off += n
            }
            String(arr, 0, off, Charsets.UTF_8)
        } else ""
        return SimpleHttpReq(first[0].uppercase(Locale.US), first[1], bodyBytes)
    }

    private fun writeHttpResponse(
        out: BufferedOutputStream,
        code: Int,
        reason: String,
        contentType: String,
        body: ByteArray
    ) {
        val hdr = StringBuilder()
            .append("HTTP/1.1 ").append(code).append(' ').append(reason).append("\r\n")
            .append("Content-Type: ").append(contentType).append("\r\n")
            .append("Content-Length: ").append(body.size).append("\r\n")
            .append("Cache-Control: no-store\r\n")
            .append("Access-Control-Allow-Origin: *\r\n")
            .append("Access-Control-Allow-Methods: GET, POST, OPTIONS\r\n")
            .append("Access-Control-Allow-Headers: Content-Type\r\n")
            .append("Connection: close\r\n\r\n")
            .toString()
        out.write(hdr.toByteArray(Charsets.ISO_8859_1))
        if (body.isNotEmpty()) out.write(body)
        out.flush()
    }

    private fun buildLoopbackCallbackHtml(): String = """
        <!DOCTYPE html>
        <html lang="it">
        <head>
          <meta charset="utf-8">
          <meta name="viewport" content="width=device-width,initial-scale=1">
          <title>G MUSIC - Accesso Google</title>
          <style>
            body{margin:0;background:#0d0e11;color:#f4f4f6;font-family:system-ui,-apple-system,sans-serif;display:flex;align-items:center;justify-content:center;min-height:100vh;padding:24px;text-align:center}
            .box{max-width:340px;width:100%;padding:24px;border-radius:20px;background:rgba(255,255,255,0.06);border:1px solid rgba(255,255,255,0.14)}
            h2{margin:0 0 8px;font-size:18px}
            p{margin:0 0 18px;font-size:13.5px;opacity:0.78;line-height:1.45}
            a.btn{display:inline-block;padding:12px 20px;border-radius:14px;background:#fff;color:#0d0e11;text-decoration:none;font-weight:800;font-size:14px}
          </style>
        </head>
        <body>
          <div class="box">
            <h2 id="st">Accesso Google completato</h2>
            <p id="sub">Ritorno automatico a G MUSIC...</p>
            <a class="btn" id="back-btn" href="$CUSTOM_SCHEME_DONE_URI">Torna a G MUSIC</a>
          </div>
          <script>
            (function(){
              var h = (window.location.hash || '').replace(/^#/, '');
              var q = (window.location.search || '').replace(/^\?/, '');
              var payload = [h, q].filter(Boolean).join('&') || 'error=empty_callback';
              var deepLink = 'com.gmusic.app://oauth2redirect#' + payload;
              var backBtn = document.getElementById('back-btn');
              if (backBtn) backBtn.setAttribute('href', deepLink);
              fetch('/oauth2done', {
                method: 'POST',
                headers: {'Content-Type': 'text/plain'},
                body: payload,
                keepalive: true
              }).catch(function(){}).finally(function(){
                setTimeout(function(){ window.location.replace(deepLink); }, 90);
              });
            })();
          </script>
        </body>
        </html>
    """.trimIndent()

    @PluginMethod
    fun authorizeDriveCustomTab(call: PluginCall) {
        val act = activity
        val clientId = call.getString("clientId")?.trim() ?: ""
        if (act == null) {
            call.reject("Activity non disponibile")
            return
        }
        if (clientId.isBlank()) {
            call.reject("Inserisci un Google Client ID valido")
            return
        }

        val verifier = generateCodeVerifier()
        val challenge = generateCodeChallenge(verifier)
        pendingCustomTabCall = call
        pendingCodeVerifier = verifier
        pendingClientId = clientId

        val authUri = Uri.parse("https://accounts.google.com/o/oauth2/v2/auth").buildUpon()
            .appendQueryParameter("client_id", clientId)
            .appendQueryParameter("redirect_uri", REDIRECT_URI)
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("scope", DRIVE_SCOPE)
            .appendQueryParameter("code_challenge", challenge)
            .appendQueryParameter("code_challenge_method", "S256")
            .appendQueryParameter("prompt", "select_account")
            .build()

        act.runOnUiThread {
            try {
                val customTabs = CustomTabsIntent.Builder().setShowTitle(true).build()
                customTabs.launchUrl(act, authUri)
            } catch (t: Throwable) {
                pendingCustomTabCall = null
                call.reject("Impossibile aprire Chrome Custom Tab: ${t.message}")
            }
        }
    }

    private fun generateCodeVerifier(): String {
        val bytes = ByteArray(32)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    private fun generateCodeChallenge(verifier: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII))
        return Base64.encodeToString(digest, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    private fun fingerprint(bytes: ByteArray, algorithm: String): String {
        val digest = MessageDigest.getInstance(algorithm).digest(bytes)
        return digest.joinToString(":") { "%02X".format(it) }
    }
}
