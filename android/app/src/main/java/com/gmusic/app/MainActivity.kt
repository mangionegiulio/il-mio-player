package com.gmusic.app

import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.webkit.WebSettings
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.WindowCompat
import com.getcapacitor.BridgeActivity
import com.getcapacitor.ServerPath
import java.io.File

class MainActivity : BridgeActivity() {

    private var pendingIntentSenderCallback: ((ActivityResult) -> Unit)? = null

    private val intentSenderLauncher: ActivityResultLauncher<IntentSenderRequest> =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
            val cb = pendingIntentSenderCallback
            pendingIntentSenderCallback = null
            cb?.invoke(result)
        }

    fun launchIntentSender(sender: IntentSender, callback: (ActivityResult) -> Unit) {
        pendingIntentSenderCallback = callback
        val req = IntentSenderRequest.Builder(sender).build()
        intentSenderLauncher.launch(req)
    }

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        // 1. Edge-to-edge system bars & camera cutout rendering before inflating views
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val lp = window.attributes
            lp.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            window.attributes = lp
        }

        // 2. Start local loopback audio/cover streaming server
        GMusicLocalStreamServer.ensureStarted(this)

        // 3. Configure OTA bundle with crash-rollback guard BEFORE Bridge loads
        configureBootServerPath()

        // 4. Register all custom native Kotlin plugins BEFORE super.onCreate
        registerPlugin(GMusicSystemUiPlugin::class.java)
        registerPlugin(GMusicLocalLibraryPlugin::class.java)
        registerPlugin(GMusicMediaSessionPlugin::class.java)
        registerPlugin(GMusicGoogleAuthPlugin::class.java)
        registerPlugin(GMusicUpdaterPlugin::class.java)

        super.onCreate(savedInstanceState)

        // Allow async track transitions / Auto-Mix & local loopback 127.0.0.1 HTTP streaming
        bridge?.webView?.settings?.apply {
            mediaPlaybackRequiresUserGesture = false
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        }
    }

    override fun onResume() {
        super.onResume()
        GMusicGoogleAuthPlugin.onActivityResumed()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val data = intent.data
        if (data != null && data.scheme == "com.gmusic.app") {
            GMusicGoogleAuthPlugin.handleOAuthRedirect(data)
        }
    }

    override fun onDestroy() {
        GMusicLocalStreamServer.stop()
        super.onDestroy()
    }

    private fun configureBootServerPath() {
        val prefs = getSharedPreferences(GMusicUpdaterPlugin.PREFS_OTA, Context.MODE_PRIVATE)
        val otaPath = prefs.getString(GMusicUpdaterPlugin.KEY_OTA_PATH, null) ?: return
        val installedCode = prefs.getInt(GMusicUpdaterPlugin.KEY_INSTALLED_VERSION_CODE, 0)
        val failCount = prefs.getInt(GMusicUpdaterPlugin.KEY_BOOT_FAIL_COUNT, 0)

        // If binary upgraded or boot crashed twice, roll back safely to bundled APK web assets
        if (installedCode > 0 && BuildConfig.VERSION_CODE > installedCode) {
            File(filesDir, "gmusic_ota").deleteRecursively()
            prefs.edit()
                .remove(GMusicUpdaterPlugin.KEY_OTA_PATH)
                .remove(GMusicUpdaterPlugin.KEY_OTA_VERSION)
                .remove(GMusicUpdaterPlugin.KEY_OTA_COMMIT)
                .remove(GMusicUpdaterPlugin.KEY_OTA_BUNDLE_HASH)
                .putInt(GMusicUpdaterPlugin.KEY_BOOT_FAIL_COUNT, 0)
                .apply()
            return
        }

        val indexFile = File(otaPath, "index.html")
        if (!indexFile.exists() || failCount >= 2) {
            prefs.edit()
                .remove(GMusicUpdaterPlugin.KEY_OTA_PATH)
                .remove(GMusicUpdaterPlugin.KEY_OTA_VERSION)
                .remove(GMusicUpdaterPlugin.KEY_OTA_COMMIT)
                .remove(GMusicUpdaterPlugin.KEY_OTA_BUNDLE_HASH)
                .putInt(GMusicUpdaterPlugin.KEY_BOOT_FAIL_COUNT, 0)
                .apply()
            return
        }

        // Increment boot fail counter; native-bridge resets it to 0 once JS init() completes
        prefs.edit().putInt(GMusicUpdaterPlugin.KEY_BOOT_FAIL_COUNT, failCount + 1).apply()
        bridgeBuilder.setServerPath(ServerPath(ServerPath.PathType.BASE_PATH, otaPath))
    }
}
