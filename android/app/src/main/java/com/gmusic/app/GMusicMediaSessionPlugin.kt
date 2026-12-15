package com.gmusic.app

import android.Manifest
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.util.Base64
import androidx.core.content.ContextCompat
import com.getcapacitor.JSObject
import com.getcapacitor.PermissionState
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.getcapacitor.annotation.Permission
import com.getcapacitor.annotation.PermissionCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import java.net.URL

@CapacitorPlugin(
    name = "GMusicMediaSession",
    permissions = [
        Permission(alias = "notifications", strings = [Manifest.permission.POST_NOTIFICATIONS])
    ]
)
class GMusicMediaSessionPlugin : Plugin() {

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var lastArtworkUrl: String = ""
    private var serviceStartedOnce = false
    private var notifPermissionPrompted = false

    override fun load() {
        GMusicPlaybackService.onMediaAction = { action, seekMs, reason ->
            val data = JSObject().put("action", action)
            if (seekMs != null) data.put("seekMs", seekMs)
            if (reason != null) data.put("reason", reason)
            notifyListeners("mediaAction", data)
        }
        GMusicPlaybackService.onAudioFocusEvent = { ev ->
            notifyListeners("audioFocusChange", JSObject().put("event", ev))
        }
    }

    @PluginMethod
    fun updateMetadata(call: PluginCall) {
        val title = call.getString("title") ?: "G MUSIC"
        val artist = call.getString("artist") ?: ""
        val album = call.getString("album") ?: "G MUSIC"
        val durationMs = call.getDouble("durationMs")?.toLong() ?: GMusicPlaybackService.currentDurationMs
        val artworkUrl = call.getString("artworkUrl") ?: ""

        GMusicPlaybackService.currentTitle = title
        GMusicPlaybackService.currentArtist = artist
        GMusicPlaybackService.currentAlbum = album
        if (durationMs > 0) GMusicPlaybackService.currentDurationMs = durationMs

        if (artworkUrl.isBlank()) {
            lastArtworkUrl = ""
            GMusicPlaybackService.currentArtwork = null
            dispatchServiceUpdate(startForegroundIfNeeded = GMusicPlaybackService.currentIsPlaying)
            call.resolve()
            return
        }

        if (artworkUrl == lastArtworkUrl && GMusicPlaybackService.currentArtwork != null) {
            dispatchServiceUpdate(startForegroundIfNeeded = GMusicPlaybackService.currentIsPlaying)
            call.resolve()
            return
        }

        lastArtworkUrl = artworkUrl
        ioScope.launch {
            val bmp = decodeArtworkBitmap(artworkUrl)
            if (lastArtworkUrl == artworkUrl) {
                GMusicPlaybackService.currentArtwork = bmp
                dispatchServiceUpdate(startForegroundIfNeeded = GMusicPlaybackService.currentIsPlaying)
            }
            call.resolve()
        }
    }

    @PluginMethod
    fun updatePlaybackState(call: PluginCall) {
        val isPlaying = call.getBoolean("isPlaying", false) ?: false
        val positionMs = call.getDouble("positionMs")?.toLong() ?: 0L
        val durationMs = call.getDouble("durationMs")?.toLong() ?: GMusicPlaybackService.currentDurationMs
        val speed = call.getDouble("playbackRate")?.toFloat() ?: 1.0f

        GMusicPlaybackService.currentIsPlaying = isPlaying
        GMusicPlaybackService.currentPositionMs = positionMs.coerceAtLeast(0L)
        if (durationMs > 0) GMusicPlaybackService.currentDurationMs = durationMs
        GMusicPlaybackService.currentSpeed = if (speed > 0f) speed else 1.0f

        if (isPlaying && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notifPermissionPrompted) {
            if (getPermissionState("notifications") != PermissionState.GRANTED) {
                notifPermissionPrompted = true
                requestPermissionForAlias("notifications", call, "notifPermCallback")
                dispatchServiceUpdate(startForegroundIfNeeded = true)
                return
            }
        }

        dispatchServiceUpdate(startForegroundIfNeeded = isPlaying)
        call.resolve()
    }

    @PermissionCallback
    private fun notifPermCallback(call: PluginCall) {
        dispatchServiceUpdate(startForegroundIfNeeded = GMusicPlaybackService.currentIsPlaying)
        call.resolve()
    }

    @PluginMethod
    fun stopService(call: PluginCall) {
        GMusicPlaybackService.currentIsPlaying = false
        serviceStartedOnce = false
        try {
            val intent = Intent(context, GMusicPlaybackService::class.java)
                .setAction(GMusicPlaybackService.ACTION_STOP)
            context.startService(intent)
        } catch (_: Throwable) {}
        call.resolve()
    }

    private fun dispatchServiceUpdate(startForegroundIfNeeded: Boolean) {
        if (!startForegroundIfNeeded && !serviceStartedOnce) return
        val intent = Intent(context, GMusicPlaybackService::class.java)
            .setAction(GMusicPlaybackService.ACTION_UPDATE)
        try {
            if (startForegroundIfNeeded) {
                serviceStartedOnce = true
                ContextCompat.startForegroundService(context, intent)
            } else {
                context.startService(intent)
            }
        } catch (_: Throwable) {}
    }

    private fun decodeArtworkBitmap(urlStr: String): Bitmap? {
        return try {
            val rawBytes: ByteArray = if (urlStr.startsWith("data:", true)) {
                val comma = urlStr.indexOf(',')
                if (comma < 0) return null
                Base64.decode(urlStr.substring(comma + 1), Base64.DEFAULT)
            } else if (urlStr.startsWith("http://", true) || urlStr.startsWith("https://", true)) {
                val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 5000
                    readTimeout = 5000
                    instanceFollowRedirects = true
                }
                try {
                    if (conn.responseCode !in 200..299) return null
                    conn.inputStream.use { it.readBytes() }
                } finally {
                    conn.disconnect()
                }
            } else {
                return null
            }

            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, boundsOpts)
            var sample = 1
            val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
            while (maxDim / sample > 512) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
        } catch (_: Throwable) {
            null
        }
    }
}
