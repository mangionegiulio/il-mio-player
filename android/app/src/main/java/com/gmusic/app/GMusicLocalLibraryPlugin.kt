package com.gmusic.app

import android.Manifest
import android.app.Activity
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.result.ActivityResult
import androidx.documentfile.provider.DocumentFile
import com.getcapacitor.JSArray
import com.getcapacitor.JSObject
import com.getcapacitor.PermissionState
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.ActivityCallback
import com.getcapacitor.annotation.CapacitorPlugin
import com.getcapacitor.annotation.Permission
import com.getcapacitor.annotation.PermissionCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Locale

@CapacitorPlugin(
    name = "GMusicLocalLibrary",
    permissions = [
        Permission(alias = "audio", strings = [Manifest.permission.READ_MEDIA_AUDIO]),
        Permission(alias = "storage", strings = [Manifest.permission.READ_EXTERNAL_STORAGE])
    ]
)
class GMusicLocalLibraryPlugin : Plugin() {

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        private const val PREFS_FOLDERS = "gmusic_local_folders"
        private const val KEY_FOLDERS_JSON = "folders_json"
        private val AUDIO_EXT_REGEX = Regex("\\.(mp3|m4a|aac|flac|wav|ogg|opus|webm|wma|aiff|alac|m4b)$", RegexOption.IGNORE_CASE)
    }

    @PluginMethod
    fun pickMusicFolder(call: PluginCall) {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
                    Intent.FLAG_GRANT_PREFIX_URI_PERMISSION
            )
        }
        startActivityForResult(call, intent, "pickFolderResult")
    }

    @ActivityCallback
    private fun pickFolderResult(call: PluginCall?, result: ActivityResult) {
        if (call == null) return
        if (result.resultCode != Activity.RESULT_OK || result.data?.data == null) {
            call.resolve(JSObject().put("cancelled", true).put("tracks", JSArray()))
            return
        }
        val treeUri = result.data!!.data!!
        val takeFlags = (result.data!!.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION)
            .let { if (it == 0) Intent.FLAG_GRANT_READ_URI_PERMISSION else it }
        try {
            context.contentResolver.takePersistableUriPermission(treeUri, takeFlags)
        } catch (_: Throwable) {}

        val docTree = DocumentFile.fromTreeUri(context, treeUri)
        val folderName = docTree?.name ?: "Cartella Musica"
        saveFolderRecord(treeUri.toString(), folderName)

        ioScope.launch {
            try {
                val tracks = if (docTree != null) scanTreeFolder(docTree, treeUri.toString()) else JSArray()
                val res = JSObject()
                res.put("cancelled", false)
                res.put("folderUri", treeUri.toString())
                res.put("folderName", folderName)
                res.put("tracks", tracks)
                call.resolve(res)
            } catch (t: Throwable) {
                call.reject("Errore scansione cartella: ${t.message}")
            }
        }
    }

    @PluginMethod
    fun getSavedFolders(call: PluginCall) {
        call.resolve(JSObject().put("folders", loadFoldersJsArray()))
    }

    @PluginMethod
    fun removeSavedFolder(call: PluginCall) {
        val uriStr = call.getString("uri") ?: ""
        if (uriStr.isNotEmpty()) {
            val prefs = context.getSharedPreferences(PREFS_FOLDERS, Context.MODE_PRIVATE)
            val arr = loadFoldersJsonArray()
            val next = JSONArray()
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                if (item.optString("uri") != uriStr) next.put(item)
            }
            prefs.edit().putString(KEY_FOLDERS_JSON, next.toString()).apply()
            try {
                context.contentResolver.releasePersistableUriPermission(
                    Uri.parse(uriStr),
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Throwable) {}
        }
        call.resolve(JSObject().put("folders", loadFoldersJsArray()))
    }

    @PluginMethod
    fun scanSavedFolders(call: PluginCall) {
        ioScope.launch {
            try {
                val arr = loadFoldersJsonArray()
                val allTracks = JSArray()
                val validFolders = JSONArray()
                for (i in 0 until arr.length()) {
                    val fObj = arr.optJSONObject(i) ?: continue
                    val uriStr = fObj.optString("uri")
                    if (uriStr.isBlank()) continue
                    val treeUri = Uri.parse(uriStr)
                    val docTree = DocumentFile.fromTreeUri(context, treeUri)
                    if (docTree != null && docTree.canRead()) {
                        validFolders.put(fObj)
                        val folderTracks = scanTreeFolder(docTree, uriStr)
                        for (j in 0 until folderTracks.length()) {
                            allTracks.put(folderTracks.get(j))
                        }
                    }
                }
                context.getSharedPreferences(PREFS_FOLDERS, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_FOLDERS_JSON, validFolders.toString())
                    .apply()
                call.resolve(
                    JSObject()
                        .put("folders", loadFoldersJsArray())
                        .put("tracks", allTracks)
                )
            } catch (t: Throwable) {
                call.reject("Errore scansione cartelle salvate: ${t.message}")
            }
        }
    }

    @PluginMethod
    fun scanDeviceAudio(call: PluginCall) {
        val alias = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) "audio" else "storage"
        if (getPermissionState(alias) != PermissionState.GRANTED) {
            requestPermissionForAlias(alias, call, "scanDeviceAudioPermCallback")
            return
        }
        runMediaStoreScan(call)
    }

    @PermissionCallback
    private fun scanDeviceAudioPermCallback(call: PluginCall) {
        val alias = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) "audio" else "storage"
        if (getPermissionState(alias) != PermissionState.GRANTED) {
            call.reject("Permesso lettura audio negato")
            return
        }
        runMediaStoreScan(call)
    }

    @PluginMethod
    fun getStreamUrl(call: PluginCall) {
        val uriStr = call.getString("uri")
        if (uriStr.isNullOrBlank()) {
            call.reject("Missing uri")
            return
        }
        val streamUrl = GMusicLocalStreamServer.buildAudioStreamUrl(context, uriStr)
        call.resolve(JSObject().put("streamUrl", streamUrl))
    }

    private fun runMediaStoreScan(call: PluginCall) {
        ioScope.launch {
            try {
                val tracks = JSArray()
                val projection = arrayOf(
                    MediaStore.Audio.Media._ID,
                    MediaStore.Audio.Media.DISPLAY_NAME,
                    MediaStore.Audio.Media.TITLE,
                    MediaStore.Audio.Media.ARTIST,
                    MediaStore.Audio.Media.ALBUM,
                    MediaStore.Audio.Media.ALBUM_ID,
                    MediaStore.Audio.Media.DURATION,
                    MediaStore.Audio.Media.SIZE,
                    MediaStore.Audio.Media.DATE_MODIFIED,
                    MediaStore.Audio.Media.YEAR
                )
                val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
                val sortOrder = "${MediaStore.Audio.Media.DATE_MODIFIED} DESC"
                val albumArtBase = Uri.parse("content://media/external/audio/albumart")

                context.contentResolver.query(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    projection,
                    selection,
                    null,
                    sortOrder
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                    val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
                    val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                    val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                    val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                    val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                    val durCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                    val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
                    val modCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_MODIFIED)
                    val yearCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.YEAR)

                    while (cursor.moveToNext()) {
                        val mediaId = cursor.getLong(idCol)
                        val fileName = cursor.getString(nameCol) ?: "track_$mediaId.mp3"
                        if (!isAudioFileName(fileName, null)) continue

                        val contentUri = ContentUris.withAppendedId(
                            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                            mediaId
                        )
                        val durMs = cursor.getLong(durCol)
                        if (durMs in 1..4999) continue // Skip ultra-short UI notification sounds

                        val albumId = cursor.getLong(albumIdCol)
                        val coverUrl = if (albumId > 0) {
                            cacheAlbumArtFromUri(ContentUris.withAppendedId(albumArtBase, albumId), "alb_$albumId")
                        } else ""

                        val rawArtist = cursor.getString(artistCol) ?: ""
                        val cleanArtist = if (rawArtist.equals("<unknown>", true) || rawArtist.isBlank()) {
                            "Artista sconosciuto"
                        } else rawArtist
                        val rawAlbum = cursor.getString(albumCol) ?: ""
                        val cleanAlbum = if (rawAlbum.equals("<unknown>", true) || rawAlbum.isBlank()) {
                            "Album sconosciuto"
                        } else rawAlbum
                        val rawTitle = cursor.getString(titleCol) ?: ""
                        val cleanTitle = rawTitle.ifBlank { fileName.replace(Regex("\\.[^.]+$"), "") }
                        val yr = cursor.getInt(yearCol).let { if (it > 1900) it.toString() else "" }

                        val obj = JSObject().apply {
                            put("id", "and_" + sha1Short(contentUri.toString()))
                            put("uri", contentUri.toString())
                            put("streamUrl", GMusicLocalStreamServer.buildAudioStreamUrl(context, contentUri.toString()))
                            put("coverUrl", coverUrl)
                            put("file", fileName)
                            put("title", cleanTitle)
                            put("artist", cleanArtist)
                            put("album", cleanAlbum)
                            put("year", yr)
                            put("genre", "")
                            put("duration", (durMs / 1000.0))
                            put("size", cursor.getLong(sizeCol))
                            put("mod", cursor.getLong(modCol) * 1000L)
                            put("folderUri", "mediastore")
                        }
                        tracks.put(obj)
                    }
                }
                call.resolve(JSObject().put("tracks", tracks))
            } catch (t: Throwable) {
                call.reject("Errore scansione MediaStore: ${t.message}")
            }
        }
    }

    private fun scanTreeFolder(root: DocumentFile, folderUri: String): JSArray {
        val out = JSArray()
        val stack = ArrayDeque<DocumentFile>()
        stack.add(root)
        while (stack.isNotEmpty()) {
            val current = stack.removeFirst()
            val children = try { current.listFiles() } catch (_: Throwable) { emptyArray() }
            for (child in children) {
                if (child.isDirectory) {
                    stack.addLast(child)
                    continue
                }
                val name = child.name ?: continue
                if (!isAudioFileName(name, child.type)) continue
                val trackObj = extractSafTrack(child, name, folderUri)
                if (trackObj != null) out.put(trackObj)
            }
        }
        return out
    }

    private fun extractSafTrack(doc: DocumentFile, fileName: String, folderUri: String): JSObject? {
        val uri = doc.uri
        val uriStr = uri.toString()
        val id = "and_" + sha1Short(uriStr)

        var title = fileName.replace(Regex("\\.[^.]+$"), "")
        var artist = "Artista sconosciuto"
        var album = "Album sconosciuto"
        var year = ""
        var genre = ""
        var durationSec = 0.0
        var coverUrl = ""

        val mmr = MediaMetadataRetriever()
        try {
            mmr.setDataSource(context, uri)
            mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)?.trim()?.takeIf { it.isNotEmpty() }?.let { title = it }
            mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)?.trim()?.takeIf { it.isNotEmpty() }?.let { artist = it }
            mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)?.trim()?.takeIf { it.isNotEmpty() }?.let { album = it }
            mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE)?.trim()?.takeIf { it.isNotEmpty() }?.let { genre = it }
            mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_YEAR)?.trim()?.let { y ->
                val m = Regex("(19|20)\\d{2}").find(y)
                if (m != null) year = m.value
            }
            mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()?.let { ms ->
                durationSec = ms / 1000.0
            }
            val pic = mmr.embeddedPicture
            if (pic != null && pic.isNotEmpty()) {
                coverUrl = cacheCoverBytes(pic, "cov_$id")
            }
        } catch (_: Throwable) {
        } finally {
            try { mmr.release() } catch (_: Throwable) {}
        }

        return JSObject().apply {
            put("id", id)
            put("uri", uriStr)
            put("streamUrl", GMusicLocalStreamServer.buildAudioStreamUrl(context, uriStr))
            put("coverUrl", coverUrl)
            put("file", fileName)
            put("title", title)
            put("artist", artist)
            put("album", album)
            put("year", year)
            put("genre", genre)
            put("duration", durationSec)
            put("size", doc.length())
            put("mod", doc.lastModified())
            put("folderUri", folderUri)
        }
    }

    private fun cacheAlbumArtFromUri(artUri: Uri, key: String): String {
        val outFile = File(GMusicLocalStreamServer.getCoversDir(context), "$key.jpg")
        if (outFile.exists() && outFile.length() > 0) {
            return GMusicLocalStreamServer.buildCoverUrl(context, outFile.name)
        }
        return try {
            context.contentResolver.openInputStream(artUri)?.use { inp ->
                val bytes = inp.readBytes()
                if (bytes.isNotEmpty()) {
                    FileOutputStream(outFile).use { it.write(bytes) }
                    GMusicLocalStreamServer.buildCoverUrl(context, outFile.name)
                } else ""
            } ?: ""
        } catch (_: Throwable) {
            ""
        }
    }

    private fun cacheCoverBytes(bytes: ByteArray, key: String): String {
        val isPng = bytes.size >= 4 && bytes[0] == 0x89.toByte() && bytes[1] == 0x50.toByte()
        val ext = if (isPng) "png" else "jpg"
        val outFile = File(GMusicLocalStreamServer.getCoversDir(context), "$key.$ext")
        if (!outFile.exists() || outFile.length() == 0L) {
            try {
                FileOutputStream(outFile).use { it.write(bytes) }
            } catch (_: Throwable) {
                return ""
            }
        }
        return GMusicLocalStreamServer.buildCoverUrl(context, outFile.name)
    }

    private fun isAudioFileName(name: String, mime: String?): Boolean {
        if (AUDIO_EXT_REGEX.containsMatchIn(name)) return true
        if (!mime.isNullOrBlank()) {
            val low = mime.lowercase(Locale.US)
            if (low.startsWith("audio/") || low == "video/mp4") return true
        }
        return false
    }

    private fun saveFolderRecord(uri: String, name: String) {
        val prefs = context.getSharedPreferences(PREFS_FOLDERS, Context.MODE_PRIVATE)
        val arr = loadFoldersJsonArray()
        val next = JSONArray()
        var found = false
        for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            if (item.optString("uri") == uri) {
                next.put(JSONObject().put("uri", uri).put("name", name))
                found = true
            } else {
                next.put(item)
            }
        }
        if (!found) {
            next.put(JSONObject().put("uri", uri).put("name", name))
        }
        prefs.edit().putString(KEY_FOLDERS_JSON, next.toString()).apply()
    }

    private fun loadFoldersJsonArray(): JSONArray {
        val raw = context.getSharedPreferences(PREFS_FOLDERS, Context.MODE_PRIVATE)
            .getString(KEY_FOLDERS_JSON, "[]") ?: "[]"
        return try { JSONArray(raw) } catch (_: Throwable) { JSONArray() }
    }

    private fun loadFoldersJsArray(): JSArray {
        val src = loadFoldersJsonArray()
        val out = JSArray()
        for (i in 0 until src.length()) {
            val o = src.optJSONObject(i) ?: continue
            out.put(JSObject().put("uri", o.optString("uri")).put("name", o.optString("name")))
        }
        return out
    }

    private fun sha1Short(value: String): String {
        val digest = MessageDigest.getInstance("SHA-1").digest(value.toByteArray(Charsets.UTF_8))
        return digest.take(10).joinToString("") { "%02x".format(it) }
    }
}
