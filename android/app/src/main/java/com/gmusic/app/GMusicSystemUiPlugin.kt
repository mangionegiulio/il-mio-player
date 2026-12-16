package com.gmusic.app

import android.graphics.Color
import android.os.Build
import android.view.WindowManager
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin

@CapacitorPlugin(name = "GMusicSystemUi")
class GMusicSystemUiPlugin : Plugin() {

    private var edgeToEdgeApplied = false
    private var lastDarkContent: Boolean? = null

    override fun load() {
        activity?.runOnUiThread { applyEdgeToEdge(isDarkContent = false) }
    }

    @PluginMethod
    fun setSystemBarStyle(call: PluginCall) {
        val isDarkContent = call.getBoolean("isDarkContent", false) ?: false
        activity?.runOnUiThread {
            applyEdgeToEdge(isDarkContent)
            call.resolve()
        } ?: call.resolve()
    }

    @PluginMethod
    fun getSystemInsets(call: PluginCall) {
        val act = activity
        if (act == null) {
            call.resolve(JSObject().put("top", 0).put("bottom", 0).put("left", 0).put("right", 0))
            return
        }
        act.runOnUiThread {
            val rootInsets = ViewCompat.getRootWindowInsets(act.window.decorView)
            val density = act.resources.displayMetrics.density.coerceAtLeast(1f)
            if (rootInsets == null) {
                call.resolve(JSObject().put("top", 0).put("bottom", 0).put("left", 0).put("right", 0))
                return@runOnUiThread
            }
            val mask = WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            val insets = rootInsets.getInsetsIgnoringVisibility(mask)
            val obj = JSObject()
            obj.put("top", Math.round(insets.top / density))
            obj.put("bottom", Math.round(insets.bottom / density))
            obj.put("left", Math.round(insets.left / density))
            obj.put("right", Math.round(insets.right / density))
            call.resolve(obj)
        }
    }

    @Suppress("DEPRECATION")
    private fun applyEdgeToEdge(isDarkContent: Boolean) {
        val act = activity ?: return
        val win = act.window ?: return
        if (!edgeToEdgeApplied) {
            WindowCompat.setDecorFitsSystemWindows(win, false)
            win.statusBarColor = Color.TRANSPARENT
            win.navigationBarColor = Color.TRANSPARENT
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                win.isStatusBarContrastEnforced = false
                win.isNavigationBarContrastEnforced = false
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val lp = win.attributes
                lp.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                win.attributes = lp
            }
            edgeToEdgeApplied = true
        }
        if (lastDarkContent != isDarkContent) {
            val controller = WindowInsetsControllerCompat(win, win.decorView)
            controller.isAppearanceLightStatusBars = isDarkContent
            controller.isAppearanceLightNavigationBars = isDarkContent
            lastDarkContent = isDarkContent
        }
    }
}
