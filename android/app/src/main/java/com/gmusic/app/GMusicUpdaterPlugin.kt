package com.gmusic.app

import android.content.Context
import android.content.Intent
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

        const val GITHUB_OWNER = "mangionegiulio"
        const val GITHUB_REPO = "il-mio-player"
        const val UPDATE_BRANCH = "apk"
        const val RELEASE_TAG = "apk-latest"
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
            .put("activeOtaVersion", if (isOtaActive) otaVersion else bundled?.optString("webVersion", BuildConfig.VERSION_NAME))
            .put("activeOtaCommit", if (isOtaActive) otaCommit else bundled?.optString("commitSha", ""))
            .put("activeOtaBundleHash", if (isOtaActive) (otaBundleHash ?: "") else bundled?.optString("bundleHash", ""))
            .put("bundledWebVersion", bundled?.optString("webVersion", BuildConfig.VERSION_NAME) ?: BuildConfig.VERSION_NAME)
            .put("bundledCommitSha", bundled?.optString("commitSha", "") ?: "")
            .put("bundledBundleHash", bundled?.optString("bundleHash", "") ?: "")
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

                // 1. Check live OTA manifest from branch `apk`
                val otaUrl = "https://raw.githubusercontent.com/$GITHUB_OWNER/$GITHUB_REPO/$UPDATE_BRANCH/www/ota-manifest.json?t=${System.currentTimeMillis()}"
                val otaJsonStr = fetchTextWithRedirects(otaUrl)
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
                val relText = fetchTextWithRedirects(
                    releaseApiUrl,
                    mapOf("Accept" to "application/vnd.github+json", "User-Agent" to "GMusic-Android")
                )
                val releaseReachable = !relText.isNullOrBlank()
                if (!relText.isNullOrBlank()) {
                    val relJson = JSONObject(relText)
                    val assets = relJson.optJSONArray("assets") ?: JSONArray()
                    var metaAssetUrl: String? = null
                    var apkAssetUrl: String? = null
                    var apkSize: Long = 0L
                    for (i in 0 until assets.length()) {
                        val a = assets.optJSONObject(i) ?: continue
                        val name = a.optString("name", "")
                        if (name == "apk-release.json") {
                            metaAssetUrl = a.optString("browser_download_url")
                        } else if (name.endsWith(".apk", true)) {
                            apkAssetUrl = a.optString("browser_download_url")
                            apkSize = a.optLong("size", 0L)
                        }
                    }
                    if (!metaAssetUrl.isNullOrBlank()) {
                        val metaStr = fetchTextWithRedirects(metaAssetUrl)
                        if (!metaStr.isNullOrBlank()) {
                            val metaObj = JSONObject(metaStr)
                            if (apkAssetUrl != null && !metaObj.has("downloadUrl")) {
                                metaObj.put("downloadUrl", apkAssetUrl)
                            }
                            if (apkSize > 0L && !metaObj.has("apkSize")) {
                                metaObj.put("apkSize", apkSize)
                            }
                            val remoteCode = metaObj.optInt("versionCode", 0)
                            hasApkUpdate = remoteCode > BuildConfig.VERSION_CODE
                            apkReleaseJs = JSObject.fromJSONObject(metaObj)
                        }
                    } else if (!apkAssetUrl.isNullOrBlank()) {
                        val fallback = JSONObject()
                            .put("versionCode", BuildConfig.VERSION_CODE)
                            .put("versionName", relJson.optString("name", "apk-latest"))
                            .put("downloadUrl", apkAssetUrl)
                            .put("apkSize", apkSize)
                        apkReleaseJs = JSObject.fromJSONObject(fallback)
                    }
                }

                val res = JSObject()
                    .put("hasOtaUpdate", hasOtaUpdate)
                    .put("hasApkUpdate", hasApkUpdate)
                    .put("otaReachable", otaReachable)
                    .put("releaseReachable", releaseReachable)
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
                    val otaUrl = "https://raw.githubusercontent.com/$GITHUB_OWNER/$GITHUB_REPO/$UPDATE_BRANCH/www/ota-manifest.json?t=${System.currentTimeMillis()}"
                    val txt = fetchTextWithRedirects(otaUrl)
                        ?: throw IllegalStateException("Manifest OTA non raggiungibile su branch $UPDATE_BRANCH")
                    JSONObject(txt)
                }

                val commitSha = manifestObj.optString("commitSha", System.currentTimeMillis().toString())
                    .replace(Regex("[^a-zA-Z0-9_-]"), "")
                val webVersion = manifestObj.optString("webVersion", BuildConfig.VERSION_NAME)
                val bundleHash = manifestObj.optString("bundleHash", "")
                val filesArr = manifestObj.optJSONArray("files")
                    ?: throw IllegalStateException("Nessun file nel manifest OTA")

                val otaRoot = File(context.filesDir, "gmusic_ota")
                val stagingDir = File(otaRoot, "${commitSha}_tmp")
                val finalDir = File(otaRoot, commitSha)
                stagingDir.deleteRecursively()
                stagingDir.mkdirs()

                val total = filesArr.length().coerceAtLeast(1)
                for (i in 0 until filesArr.length()) {
                    val f = filesArr.getJSONObject(i)
                    val relPath = f.getString("path").trimStart('/')
                    val expectedSha = f.optString("sha256", "")
                    val rawUrl = "https://raw.githubusercontent.com/$GITHUB_OWNER/$GITHUB_REPO/$UPDATE_BRANCH/www/$relPath?t=${System.currentTimeMillis()}"

                    val outFile = File(stagingDir, relPath)
                    outFile.parentFile?.mkdirs()

                    val bytes = fetchBytesWithRedirects(rawUrl)
                        ?: throw IllegalStateException("Download fallito per $relPath")
                    if (expectedSha.isNotBlank()) {
                        val actualSha = sha256Hex(bytes)
                        if (!actualSha.equals(expectedSha, true)) {
                            throw IllegalStateException("Verifica SHA-256 fallita per $relPath")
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

                // Cleanup old OTA versions keeping only finalDir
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

                downloadFileWithRedirects(downloadUrl, outApk) { downloaded, total ->
                    val pct = if (total > 0) ((downloaded * 100L) / total).toInt().coerceIn(0, 100) else -1
                    notifyListeners(
                        "apkDownloadProgress",
                        JSObject()
                            .put("percent", pct)
                            .put("bytesDownloaded", downloaded)
                            .put("totalBytes", total)
                    )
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
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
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
                val nextUrl = URL(URL(urlStr), loc).toString()
                return openConnectionWithRedirects(nextUrl, extraHeaders, hopsLeft - 1)
            }
        }
        return conn
    }

    private fun fetchTextWithRedirects(urlStr: String, headers: Map<String, String> = emptyMap()): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = openConnectionWithRedirects(urlStr, headers)
            if (conn.responseCode !in 200..299) null
            else conn.inputStream.bufferedReader().use { it.readText() }
        } catch (_: Throwable) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun fetchBytesWithRedirects(urlStr: String): ByteArray? {
        var conn: HttpURLConnection? = null
        return try {
            conn = openConnectionWithRedirects(urlStr)
            if (conn.responseCode !in 200..299) null
            else conn.inputStream.use { it.readBytes() }
        } catch (_: Throwable) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun downloadFileWithRedirects(
        urlStr: String,
        outFile: File,
        onProgress: (downloaded: Long, total: Long) -> Unit
    ) {
        val conn = openConnectionWithRedirects(urlStr, mapOf("User-Agent" to "GMusic-Android"))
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
