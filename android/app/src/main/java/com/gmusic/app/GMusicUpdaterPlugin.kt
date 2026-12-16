package com.gmusic.app

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.FileProvider
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

@CapacitorPlugin(name = "GMusicUpdater")
class GMusicUpdaterPlugin : Plugin() {

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        const val PREFS_OTA = "gmusic_ota"
        const val KEY_OTA_PATH = "active_ota_path"
        const val KEY_OTA_VERSION = "active_ota_version"
        const val KEY_OTA_COMMIT = "active_ota_commit"
        const val KEY_OTA_BUNDLE_HASH = "active_ota_bundle_hash"
        const val KEY_BOOT_FAIL_COUNT = "boot_fail_count"
        const val KEY_INSTALLED_VERSION_CODE = "installed_for_version_code"
        const val KEY_GITHUB_TOKEN = "github_pat_token"

        const val GITHUB_OWNER = "mangionegiulio"
        const val GITHUB_REPO = "il-mio-player"
        const val UPDATE_BRANCH = "apk"
        const val RELEASE_TAG = "apk-latest"
    }

    private fun getSavedGithubToken(): String {
        return context.getSharedPreferences(PREFS_OTA, Context.MODE_PRIVATE)
            .getString(KEY_GITHUB_TOKEN, "")
            ?.trim()
            ?: ""
    }

    private fun buildGithubHeaders(extra: Map<String, String> = emptyMap()): Map<String, String> {
        val headers = linkedMapOf("User-Agent" to "GMusic-Android")
        val token = getSavedGithubToken()
        if (token.isNotEmpty()) {
            headers["Authorization"] = "Bearer $token"
        }
        headers.putAll(extra)
        return headers
    }

    @PluginMethod
    fun setGithubToken(call: PluginCall) {
        val token = (call.getString("token") ?: "").trim()
        val edit = context.getSharedPreferences(PREFS_OTA, Context.MODE_PRIVATE).edit()
        if (token.isEmpty()) edit.remove(KEY_GITHUB_TOKEN)
        else edit.putString(KEY_GITHUB_TOKEN, token)
        edit.apply()
        call.resolve(JSObject().put("hasToken", token.isNotEmpty()))
    }

    @PluginMethod
    fun getAppInfo(call: PluginCall) {
        val prefs = context.getSharedPreferences(PREFS_OTA, Context.MODE_PRIVATE)
        val activePath = prefs.getString(KEY_OTA_PATH, null)
        val otaVersion = prefs.getString(KEY_OTA_VERSION, null)
        val otaCommit = prefs.getString(KEY_OTA_COMMIT, null)
        val otaBundleHash = prefs.getString(KEY_OTA_BUNDLE_HASH, null)
        val isOtaActive = !activePath.isNullOrBlank() && File(activePath, "index.html").exists()

        val bundled = readBundledOtaManifest()
        val obj = JSObject()
            .put("versionCode", BuildConfig.VERSION_CODE)
            .put("versionName", BuildConfig.VERSION_NAME)
            .put("branch", UPDATE_BRANCH)
            .put("isOtaActive", isOtaActive)
            .put("hasGithubToken", getSavedGithubToken().isNotEmpty())
            .put("activeOtaVersion", if (isOtaActive) otaVersion else bundled?.optString("webVersion", BuildConfig.VERSION_NAME))
            .put("activeOtaCommit", if (isOtaActive) otaCommit else bundled?.optString("commitSha", ""))
            .put("activeOtaBundleHash", if (isOtaActive) (otaBundleHash ?: "") else bundled?.optString("bundleHash", ""))
            .put("bundledWebVersion", bundled?.optString("webVersion", BuildConfig.VERSION_NAME) ?: BuildConfig.VERSION_NAME)
            .put("bundledCommitSha", bundled?.optString("commitSha", "") ?: "")
            .put("bundledBundleHash", bundled?.optString("bundleHash", "") ?: "")
            .put("installedSha1", getInstalledSigningSha1())
        call.resolve(obj)
    }

    @PluginMethod
    fun confirmOtaHealthy(call: PluginCall) {
        context.getSharedPreferences(PREFS_OTA, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_BOOT_FAIL_COUNT, 0)
            .apply()
        call.resolve()
    }

    @PluginMethod
    fun checkUpdates(call: PluginCall) {
        ioScope.launch {
            try {
                val prefs = context.getSharedPreferences(PREFS_OTA, Context.MODE_PRIVATE)
                val activePath = prefs.getString(KEY_OTA_PATH, null)
                val isOtaActive = !activePath.isNullOrBlank() && File(activePath, "index.html").exists()
                val bundled = readBundledOtaManifest()
                val currentWebVersion = (if (isOtaActive) prefs.getString(KEY_OTA_VERSION, null) else null)
                    ?: bundled?.optString("webVersion", BuildConfig.VERSION_NAME)
                    ?: BuildConfig.VERSION_NAME
                val currentCommit = (if (isOtaActive) prefs.getString(KEY_OTA_COMMIT, null) else null)
                    ?: bundled?.optString("commitSha", "")
                    ?: ""
                val currentBundleHash = (if (isOtaActive) prefs.getString(KEY_OTA_BUNDLE_HASH, null) else null)
                    ?: bundled?.optString("bundleHash", "")
                    ?: ""

                val token = getSavedGithubToken()

                // 1. Check live OTA manifest from branch `apk`
                val (otaHttpCode, otaJsonStr) = fetchOtaText("ota-manifest.json")
                val otaReachable = !otaJsonStr.isNullOrBlank()
                var otaManifestJs: JSObject? = null
                var hasOtaUpdate = false
                if (!otaJsonStr.isNullOrBlank()) {
                    val remoteOta = JSONObject(otaJsonStr)
                    val remoteVer = remoteOta.optString("webVersion", "")
                    val remoteBundleHash = remoteOta.optString("bundleHash", "")
                    val minNative = remoteOta.optInt("minNativeVersionCode", 0)
                    val nativeCompatible = minNative <= BuildConfig.VERSION_CODE
                    val verCmp = compareSemver(remoteVer, currentWebVersion)
                    if (nativeCompatible && verCmp > 0) {
                        hasOtaUpdate = true
                    } else if (nativeCompatible && verCmp == 0 && remoteBundleHash.isNotBlank() && currentBundleHash.isNotBlank() && remoteBundleHash != currentBundleHash) {
                        hasOtaUpdate = true
                    }
                    otaManifestJs = JSObject.fromJSONObject(remoteOta)
                }

                // 2. Check rolling APK release metadata on tag `apk-latest`
                var apkReleaseJs: JSObject? = null
                var hasApkUpdate = false
                val releaseApiUrl = "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/tags/$RELEASE_TAG"
                val (releaseHttpCode, relText) = fetchTextWithStatus(
                    releaseApiUrl,
                    buildGithubHeaders(mapOf("Accept" to "application/vnd.github+json"))
                )
                val releaseReachable = !relText.isNullOrBlank()
                if (!relText.isNullOrBlank()) {
                    val relJson = JSONObject(relText)
                    val assets = relJson.optJSONArray("assets") ?: JSONArray()
                    var metaBrowserUrl: String? = null
                    var metaApiUrl: String? = null
                    var apkBrowserUrl: String? = null
                    var apkApiUrl: String? = null
                    var apkSize: Long = 0L
                    for (i in 0 until assets.length()) {
                        val a = assets.optJSONObject(i) ?: continue
                        val name = a.optString("name", "")
                        if (name == "apk-release.json") {
                            metaBrowserUrl = a.optString("browser_download_url")
                            metaApiUrl = a.optString("url")
                        } else if (name.endsWith(".apk", true)) {
                            apkBrowserUrl = a.optString("browser_download_url")
                            apkApiUrl = a.optString("url")
                            apkSize = a.optLong("size", 0L)
                        }
                    }
                    val metaStr = if (token.isNotEmpty() && !metaApiUrl.isNullOrBlank()) {
                        fetchTextWithStatus(
                            metaApiUrl,
                            buildGithubHeaders(mapOf("Accept" to "application/octet-stream"))
                        ).second ?: if (!metaBrowserUrl.isNullOrBlank()) {
                            fetchTextWithStatus(metaBrowserUrl, buildGithubHeaders()).second
                        } else null
                    } else if (!metaBrowserUrl.isNullOrBlank()) {
                        fetchTextWithStatus(metaBrowserUrl, buildGithubHeaders()).second
                    } else null

                    if (!metaStr.isNullOrBlank()) {
                        val metaObj = JSONObject(metaStr)
                        if (!apkBrowserUrl.isNullOrBlank() && !metaObj.has("downloadUrl")) {
                            metaObj.put("downloadUrl", apkBrowserUrl)
                        }
                        if (!apkApiUrl.isNullOrBlank()) {
                            metaObj.put("assetApiUrl", apkApiUrl)
                        }
                        if (apkSize > 0L && !metaObj.has("apkSize")) {
                            metaObj.put("apkSize", apkSize)
                        }
                        val remoteCode = metaObj.optInt("versionCode", 0)
                        hasApkUpdate = remoteCode > BuildConfig.VERSION_CODE
                        apkReleaseJs = JSObject.fromJSONObject(metaObj)
                    } else if (!apkBrowserUrl.isNullOrBlank()) {
                        val fallback = JSONObject()
                            .put("versionCode", BuildConfig.VERSION_CODE)
                            .put("versionName", relJson.optString("name", "apk-latest"))
                            .put("downloadUrl", apkBrowserUrl)
                            .put("assetApiUrl", apkApiUrl ?: "")
                            .put("apkSize", apkSize)
                        apkReleaseJs = JSObject.fromJSONObject(fallback)
                    }
                }

                val authStatusHit = otaHttpCode in listOf(401, 403, 404) || releaseHttpCode in listOf(401, 403, 404)
                val needsAuth = !otaReachable && !releaseReachable && authStatusHit
                val installedSha1 = getInstalledSigningSha1()
                val remoteSha1 = apkReleaseJs?.optString("sha1", "")?.trim() ?: ""
                val signatureMismatch = installedSha1.isNotBlank() &&
                    remoteSha1.isNotBlank() &&
                    !installedSha1.equals(remoteSha1, ignoreCase = true)

                val res = JSObject()
                    .put("hasOtaUpdate", hasOtaUpdate)
                    .put("hasApkUpdate", hasApkUpdate)
                    .put("otaReachable", otaReachable)
                    .put("releaseReachable", releaseReachable)
                    .put("otaHttpCode", otaHttpCode)
                    .put("releaseHttpCode", releaseHttpCode)
                    .put("hasGithubToken", token.isNotEmpty())
                    .put("needsAuth", needsAuth)
                    .put("installedSha1", installedSha1)
                    .put("signatureMismatch", signatureMismatch)
                    .put("currentVersionCode", BuildConfig.VERSION_CODE)
                    .put("currentVersionName", BuildConfig.VERSION_NAME)
                    .put("currentWebVersion", currentWebVersion)
                    .put("currentCommitSha", currentCommit)
                    .put("currentBundleHash", currentBundleHash)
                if (otaManifestJs != null) res.put("otaManifest", otaManifestJs)
                if (apkReleaseJs != null) res.put("apkRelease", apkReleaseJs)
                call.resolve(res)
            } catch (t: Throwable) {
                call.reject("Errore controllo aggiornamenti: ${t.message}")
            }
        }
    }

    @PluginMethod
    fun applyOtaUpdate(call: PluginCall) {
        ioScope.launch {
            try {
                val manifestArg = call.getObject("manifest")
                val manifestObj = if (manifestArg != null) {
                    manifestArg
                } else {
                    val (otaCode, txt) = fetchOtaText("ota-manifest.json")
                    if (txt.isNullOrBlank()) {
                        throw IllegalStateException("Manifest OTA non raggiungibile su branch $UPDATE_BRANCH (HTTP $otaCode)")
                    }
                    JSONObject(txt)
                }

                val commitSha = manifestObj.optString("commitSha", "")
                    .replace(Regex("[^a-zA-Z0-9_-]"), "")
                    .ifBlank { System.currentTimeMillis().toString() }
                val webVersion = manifestObj.optString("webVersion", BuildConfig.VERSION_NAME)
                val bundleHash = manifestObj.optString("bundleHash", "")
                val safeHash = bundleHash.replace(Regex("[^a-zA-Z0-9_-]"), "").take(8)
                val dirId = if (safeHash.isNotBlank()) "${commitSha}_${safeHash}" else commitSha
                val filesArr = manifestObj.optJSONArray("files")
                    ?: throw IllegalStateException("Nessun file nel manifest OTA")

                val otaRoot = File(context.filesDir, "gmusic_ota")
                val stagingDir = File(otaRoot, "${dirId}_tmp")
                val finalDir = File(otaRoot, dirId)
                stagingDir.deleteRecursively()
                stagingDir.mkdirs()

                val total = filesArr.length().coerceAtLeast(1)
                for (i in 0 until filesArr.length()) {
                    val f = filesArr.getJSONObject(i)
                    val relPath = f.getString("path").trimStart('/')
                    val expectedSha = f.optString("sha256", "")

                    val outFile = File(stagingDir, relPath)
                    outFile.parentFile?.mkdirs()

                    val (dlCode, bytes) = fetchOtaBytes(relPath)
                    if (bytes == null) {
                        throw IllegalStateException("Download fallito per $relPath (HTTP $dlCode)")
                    }
                    if (expectedSha.isNotBlank()) {
                        val actualSha = sha256Hex(bytes)
                        val lfMatches = isTextOtaPath(relPath) && sha256Hex(normalizeLf(bytes)).equals(expectedSha, true)
                        if (!actualSha.equals(expectedSha, true) && !lfMatches) {
                            throw IllegalStateException("Verifica SHA-256 fallita per $relPath (atteso ${expectedSha.take(8)}, ricevuto ${actualSha.take(8)})")
                        }
                    }
                    FileOutputStream(outFile).use { it.write(bytes) }
                    val pct = (((i + 1) * 100) / total).coerceIn(0, 100)
                    notifyListeners(
                        "otaProgress",
                        JSObject().put("percent", pct).put("file", relPath).put("done", i + 1).put("total", total)
                    )
                }

                if (!File(stagingDir, "index.html").exists()) {
                    throw IllegalStateException("index.html mancante nel pacchetto OTA")
                }

                finalDir.deleteRecursively()
                if (!stagingDir.renameTo(finalDir)) {
                    stagingDir.copyRecursively(finalDir, overwrite = true)
                    stagingDir.deleteRecursively()
                }

                otaRoot.listFiles()?.forEach { child ->
                    if (child.absolutePath != finalDir.absolutePath) {
                        child.deleteRecursively()
                    }
                }

                context.getSharedPreferences(PREFS_OTA, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_OTA_PATH, finalDir.absolutePath)
                    .putString(KEY_OTA_VERSION, webVersion)
                    .putString(KEY_OTA_COMMIT, commitSha)
                    .putString(KEY_OTA_BUNDLE_HASH, bundleHash)
                    .putInt(KEY_INSTALLED_VERSION_CODE, BuildConfig.VERSION_CODE)
                    .putInt(KEY_BOOT_FAIL_COUNT, 0)
                    .apply()

                activity?.runOnUiThread {
                    bridge?.setServerBasePath(finalDir.absolutePath)
                }
                call.resolve(
                    JSObject()
                        .put("ok", true)
                        .put("webVersion", webVersion)
                        .put("commitSha", commitSha)
                        .put("bundleHash", bundleHash)
                )
            } catch (t: Throwable) {
                call.reject("Aggiornamento OTA fallito: ${t.message}")
            }
        }
    }

    @PluginMethod
    fun resetOta(call: PluginCall) {
        File(context.filesDir, "gmusic_ota").deleteRecursively()
        context.getSharedPreferences(PREFS_OTA, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_OTA_PATH)
            .remove(KEY_OTA_VERSION)
            .remove(KEY_OTA_COMMIT)
            .remove(KEY_OTA_BUNDLE_HASH)
            .putInt(KEY_BOOT_FAIL_COUNT, 0)
            .apply()
        activity?.runOnUiThread {
            bridge?.setServerAssetPath("public")
        }
        call.resolve(JSObject().put("ok", true))
    }

    @PluginMethod
    fun downloadAndInstallApk(call: PluginCall) {
        val downloadUrl = call.getString("downloadUrl")
            ?: "https://github.com/$GITHUB_OWNER/$GITHUB_REPO/releases/download/$RELEASE_TAG/G-MUSIC-Android.apk"
        val assetApiUrl = call.getString("assetApiUrl") ?: ""
        val fileName = call.getString("fileName") ?: "G-MUSIC-Android.apk"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(settingsIntent)
            call.resolve(JSObject().put("needsPermission", true))
            return
        }

        ioScope.launch {
            try {
                val dlDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.cacheDir
                if (!dlDir.exists()) dlDir.mkdirs()
                val outApk = File(dlDir, fileName)
                if (outApk.exists()) outApk.delete()

                val token = getSavedGithubToken()
                val useApiAsset = token.isNotEmpty() && assetApiUrl.isNotBlank()
                val targetUrl = if (useApiAsset) assetApiUrl else downloadUrl
                val headers = if (useApiAsset) {
                    buildGithubHeaders(mapOf("Accept" to "application/octet-stream"))
                } else {
                    buildGithubHeaders()
                }

                downloadFileWithRedirects(targetUrl, outApk, headers) { downloaded, total ->
                    val pct = if (total > 0) ((downloaded * 100L) / total).toInt().coerceIn(0, 100) else -1
                    notifyListeners(
                        "apkDownloadProgress",
                        JSObject()
                            .put("percent", pct)
                            .put("bytesDownloaded", downloaded)
                            .put("totalBytes", total)
                    )
                }

                val isValidApkZip = outApk.exists() && outApk.length() >= 100_000L && run {
                    val hdr = ByteArray(4)
                    val read = outApk.inputStream().use { it.read(hdr) }
                    read == 4 &&
                        hdr[0] == 0x50.toByte() &&
                        hdr[1] == 0x4B.toByte() &&
                        hdr[2] == 0x03.toByte() &&
                        hdr[3] == 0x04.toByte()
                }
                if (!isValidApkZip) {
                    outApk.delete()
                    throw IllegalStateException("File APK scaricato non valido o incompleto")
                }

                val apkUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    outApk
                )
                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(apkUri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(installIntent)
                call.resolve(JSObject().put("startedInstall", true).put("path", outApk.absolutePath))
            } catch (t: Throwable) {
                call.reject("Download/Installazione APK fallita: ${t.message}")
            }
        }
    }

    private fun readBundledOtaManifest(): JSONObject? {
        return try {
            context.assets.open("public/ota-manifest.json").bufferedReader().use {
                JSONObject(it.readText())
            }
        } catch (_: Throwable) {
            null
        }
    }

    private fun openConnectionWithRedirects(
        urlStr: String,
        extraHeaders: Map<String, String> = emptyMap(),
        hopsLeft: Int = 5
    ): HttpURLConnection {
        val parsed = URL(urlStr)
        val conn = (parsed.openConnection() as HttpURLConnection).apply {
            connectTimeout = 12000
            readTimeout = 20000
            instanceFollowRedirects = false
            for ((k, v) in extraHeaders) setRequestProperty(k, v)
        }
        val code = conn.responseCode
        if (code in listOf(301, 302, 303, 307, 308) && hopsLeft > 0) {
            val loc = conn.getHeaderField("Location")
            conn.disconnect()
            if (!loc.isNullOrBlank()) {
                val nextParsed = URL(parsed, loc)
                val sameHost = nextParsed.host.equals(parsed.host, ignoreCase = true)
                val nextHeaders = if (sameHost) {
                    extraHeaders
                } else {
                    // Strip Authorization / API Accept headers when redirecting to pre-signed CDN hosts (e.g. objects.githubusercontent.com)
                    extraHeaders.filterKeys { !it.equals("Authorization", true) && !it.equals("Accept", true) }
                }
                return openConnectionWithRedirects(nextParsed.toString(), nextHeaders, hopsLeft - 1)
            }
        }
        return conn
    }

    private fun fetchTextWithStatus(urlStr: String, headers: Map<String, String> = emptyMap()): Pair<Int, String?> {
        var conn: HttpURLConnection? = null
        return try {
            conn = openConnectionWithRedirects(urlStr, headers)
            val code = conn.responseCode
            if (code !in 200..299) {
                Pair(code, null)
            } else {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                Pair(code, body)
            }
        } catch (_: Throwable) {
            Pair(-1, null)
        } finally {
            conn?.disconnect()
        }
    }

    private fun isTextOtaPath(relPath: String): Boolean {
        val clean = relPath.lowercase()
        return clean.endsWith(".html") ||
            clean.endsWith(".js") ||
            clean.endsWith(".css") ||
            clean.endsWith(".json") ||
            clean.endsWith(".svg")
    }

    private fun normalizeLf(bytes: ByteArray): ByteArray {
        return bytes.toString(Charsets.UTF_8).replace("\r\n", "\n").toByteArray(Charsets.UTF_8)
    }

    private fun fetchOtaText(relPath: String): Pair<Int, String?> {
        val cleanPath = relPath.trimStart('/')
        val rawUrl = "https://raw.githubusercontent.com/$GITHUB_OWNER/$GITHUB_REPO/$UPDATE_BRANCH/www/$cleanPath?t=${System.currentTimeMillis()}"
        val rawRes = fetchTextWithStatus(rawUrl, buildGithubHeaders())
        if (!rawRes.second.isNullOrBlank()) return rawRes
        if (getSavedGithubToken().isNotEmpty()) {
            val apiUrl = "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/contents/www/$cleanPath?ref=$UPDATE_BRANCH"
            val apiRes = fetchTextWithStatus(apiUrl, buildGithubHeaders(mapOf("Accept" to "application/vnd.github.raw+json")))
            if (!apiRes.second.isNullOrBlank()) return apiRes
            return apiRes
        }
        return rawRes
    }

    private fun fetchOtaBytes(relPath: String): Pair<Int, ByteArray?> {
        val cleanPath = relPath.trimStart('/')
        val rawUrl = "https://raw.githubusercontent.com/$GITHUB_OWNER/$GITHUB_REPO/$UPDATE_BRANCH/www/$cleanPath?t=${System.currentTimeMillis()}"
        val rawRes = fetchBytesWithStatus(rawUrl, buildGithubHeaders())
        if (rawRes.second != null) return rawRes
        if (getSavedGithubToken().isNotEmpty()) {
            val apiUrl = "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/contents/www/$cleanPath?ref=$UPDATE_BRANCH"
            val apiRes = fetchBytesWithStatus(apiUrl, buildGithubHeaders(mapOf("Accept" to "application/vnd.github.raw+json")))
            if (apiRes.second != null) return apiRes
            return apiRes
        }
        return rawRes
    }

    private fun fetchBytesWithStatus(urlStr: String, headers: Map<String, String> = emptyMap()): Pair<Int, ByteArray?> {
        var conn: HttpURLConnection? = null
        return try {
            conn = openConnectionWithRedirects(urlStr, headers)
            val code = conn.responseCode
            if (code !in 200..299) Pair(code, null)
            else Pair(code, conn.inputStream.use { it.readBytes() })
        } catch (_: Throwable) {
            Pair(-1, null)
        } finally {
            conn?.disconnect()
        }
    }

    private fun downloadFileWithRedirects(
        urlStr: String,
        outFile: File,
        headers: Map<String, String> = mapOf("User-Agent" to "GMusic-Android"),
        onProgress: (downloaded: Long, total: Long) -> Unit
    ) {
        val conn = openConnectionWithRedirects(urlStr, headers)
        try {
            if (conn.responseCode !in 200..299) {
                throw IllegalStateException("HTTP ${conn.responseCode}")
            }
            val total = conn.contentLengthLong
            conn.inputStream.use { inp: InputStream ->
                FileOutputStream(outFile).use { fos ->
                    val buf = ByteArray(32 * 1024)
                    var downloaded = 0L
                    var lastEmit = 0L
                    while (true) {
                        val n = inp.read(buf)
                        if (n <= 0) break
                        fos.write(buf, 0, n)
                        downloaded += n
                        val now = System.currentTimeMillis()
                        if (now - lastEmit >= 180) {
                            lastEmit = now
                            onProgress(downloaded, total)
                        }
                    }
                    onProgress(downloaded, total)
                }
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun sha256Hex(bytes: ByteArray): String {
        return MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
    }

    @Suppress("DEPRECATION")
    private fun getInstalledSigningSha1(): String {
        return try {
            val certBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.GET_SIGNING_CERTIFICATES
                )
                val signers = info.signingInfo?.apkContentsSigners
                if (signers != null && signers.isNotEmpty()) signers[0].toByteArray() else null
            } else {
                val info = context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.GET_SIGNATURES
                )
                val sigs = info.signatures
                if (sigs != null && sigs.isNotEmpty()) sigs[0].toByteArray() else null
            }
            if (certBytes == null) "" else {
                MessageDigest.getInstance("SHA-1").digest(certBytes).joinToString(":") { "%02X".format(it) }
            }
        } catch (_: Throwable) {
            ""
        }
    }

    private fun compareSemver(a: String, b: String): Int {
        val pa = a.trim().split(".").map { it.toIntOrNull() ?: 0 }
        val pb = b.trim().split(".").map { it.toIntOrNull() ?: 0 }
        val len = maxOf(pa.size, pb.size)
        for (i in 0 until len) {
            val va = pa.getOrElse(i) { 0 }
            val vb = pb.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }
}
