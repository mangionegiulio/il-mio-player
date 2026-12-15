package com.gmusic.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.media.app.NotificationCompat.MediaStyle
import androidx.media.session.MediaButtonReceiver

class GMusicPlaybackService : Service() {

    companion object {
        const val CHANNEL_ID = "gmusic_playback"
        const val NOTIFICATION_ID = 7001

        const val ACTION_UPDATE = "com.gmusic.app.action.UPDATE_MEDIA"
        const val ACTION_STOP = "com.gmusic.app.action.STOP_MEDIA"

        private const val ACTION_CMD_PREV = "com.gmusic.app.cmd.PREV"
        private const val ACTION_CMD_PLAY_PAUSE = "com.gmusic.app.cmd.PLAY_PAUSE"
        private const val ACTION_CMD_NEXT = "com.gmusic.app.cmd.NEXT"

        @Volatile var currentTitle: String = "G MUSIC"
        @Volatile var currentArtist: String = ""
        @Volatile var currentAlbum: String = "G MUSIC"
        @Volatile var currentDurationMs: Long = 0L
        @Volatile var currentPositionMs: Long = 0L
        @Volatile var currentSpeed: Float = 1.0f
        @Volatile var currentIsPlaying: Boolean = false
        @Volatile var currentArtwork: Bitmap? = null

        var onMediaAction: ((action: String, seekMs: Long?, reason: String?) -> Unit)? = null
        var onAudioFocusEvent: ((event: String) -> Unit)? = null
    }

    private lateinit var mediaSession: MediaSessionCompat
    private lateinit var notificationManager: NotificationManager
    private lateinit var audioManager: AudioManager
    private var wakeLock: PowerManager.WakeLock? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var noisyRegistered = false
    private var hasAudioFocus = false
    private var pausedByTransientFocus = false

    private val noisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                onMediaAction?.invoke("pause", null, "noisy")
            }
        }
    }

    private val focusListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        when (focusChange) {
            AudioManager.AUDIOFOCUS_GAIN -> {
                onAudioFocusEvent?.invoke("unduck")
                if (pausedByTransientFocus) {
                    pausedByTransientFocus = false
                    onAudioFocusEvent?.invoke("resume")
                }
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                onAudioFocusEvent?.invoke("duck")
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                if (currentIsPlaying) {
                    pausedByTransientFocus = true
                    onAudioFocusEvent?.invoke("pause")
                }
            }
            AudioManager.AUDIOFOCUS_LOSS -> {
                pausedByTransientFocus = false
                hasAudioFocus = false
                if (currentIsPlaying) {
                    onAudioFocusEvent?.invoke("pause")
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        createChannelIfNeeded()

        mediaSession = MediaSessionCompat(this, "GMusicSession").apply {
            setCallback(object : MediaSessionCompat.Callback() {
                override fun onPlay() {
                    onMediaAction?.invoke("play", null, "session")
                }

                override fun onPause() {
                    onMediaAction?.invoke("pause", null, "session")
                }

                override fun onSkipToNext() {
                    onMediaAction?.invoke("next", null, "session")
                }

                override fun onSkipToPrevious() {
                    onMediaAction?.invoke("prev", null, "session")
                }

                override fun onSeekTo(pos: Long) {
                    onMediaAction?.invoke("seekto", pos, "session")
                }

                override fun onStop() {
                    onMediaAction?.invoke("pause", null, "stop")
                    stopForegroundCompat()
                    stopSelf()
                }
            })
            isActive = true
        }

        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "GMusic:AudioPlayback").apply {
            setReferenceCounted(false)
        }

        ContextCompat.registerReceiver(
            this,
            noisyReceiver,
            IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        noisyRegistered = true
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent != null) {
            MediaButtonReceiver.handleIntent(mediaSession, intent)
            when (intent.action) {
                ACTION_STOP -> {
                    releaseAudioFocus()
                    releaseWakeLock()
                    stopForegroundCompat()
                    stopSelf()
                    return START_NOT_STICKY
                }
                ACTION_CMD_PREV -> onMediaAction?.invoke("prev", null, "notification")
                ACTION_CMD_PLAY_PAUSE -> {
                    onMediaAction?.invoke(if (currentIsPlaying) "pause" else "play", null, "notification")
                }
                ACTION_CMD_NEXT -> onMediaAction?.invoke("next", null, "notification")
                ACTION_UPDATE -> syncSessionAndNotification()
                else -> syncSessionAndNotification()
            }
        } else {
            syncSessionAndNotification()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        releaseAudioFocus()
        releaseWakeLock()
        if (noisyRegistered) {
            try { unregisterReceiver(noisyReceiver) } catch (_: Throwable) {}
            noisyRegistered = false
        }
        try {
            mediaSession.isActive = false
            mediaSession.release()
        } catch (_: Throwable) {}
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun syncSessionAndNotification() {
        if (currentIsPlaying) {
            requestAudioFocusIfNeeded()
            acquireWakeLock()
        } else {
            releaseWakeLock()
        }

        val metaBuilder = MediaMetadataCompat.Builder()
            .putString(MediaMetadataCompat.METADATA_KEY_TITLE, currentTitle)
            .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, currentArtist)
            .putString(MediaMetadataCompat.METADATA_KEY_ALBUM, currentAlbum)
            .putLong(MediaMetadataCompat.METADATA_KEY_DURATION, currentDurationMs.coerceAtLeast(0L))
        currentArtwork?.let {
            metaBuilder.putBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART, it)
        }
        mediaSession.setMetadata(metaBuilder.build())

        val actions = PlaybackStateCompat.ACTION_PLAY or
            PlaybackStateCompat.ACTION_PAUSE or
            PlaybackStateCompat.ACTION_PLAY_PAUSE or
            PlaybackStateCompat.ACTION_SKIP_TO_NEXT or
            PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS or
            PlaybackStateCompat.ACTION_SEEK_TO or
            PlaybackStateCompat.ACTION_STOP

        val stateCode = if (currentIsPlaying) {
            PlaybackStateCompat.STATE_PLAYING
        } else {
            PlaybackStateCompat.STATE_PAUSED
        }

        val stateBuilder = PlaybackStateCompat.Builder()
            .setActions(actions)
            .setState(
                stateCode,
                currentPositionMs.coerceAtLeast(0L),
                if (currentIsPlaying) currentSpeed else 0f,
                SystemClock.elapsedRealtime()
            )
        mediaSession.setPlaybackState(stateBuilder.build())

        val notification = buildNotification()
        if (currentIsPlaying) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } else {
            notificationManager.notify(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(): Notification {
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val piFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val contentIntent = PendingIntent.getActivity(this, 10, launchIntent, piFlags)

        val prevPending = PendingIntent.getService(
            this, 11, Intent(this, GMusicPlaybackService::class.java).setAction(ACTION_CMD_PREV), piFlags
        )
        val playPausePending = PendingIntent.getService(
            this, 12, Intent(this, GMusicPlaybackService::class.java).setAction(ACTION_CMD_PLAY_PAUSE), piFlags
        )
        val nextPending = PendingIntent.getService(
            this, 13, Intent(this, GMusicPlaybackService::class.java).setAction(ACTION_CMD_NEXT), piFlags
        )

        val playPauseIcon = if (currentIsPlaying) {
            android.R.drawable.ic_media_pause
        } else {
            android.R.drawable.ic_media_play
        }
        val playPauseLabel = if (currentIsPlaying) "Pausa" else "Riproduci"

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_music)
            .setContentTitle(currentTitle.ifBlank { "G MUSIC" })
            .setContentText(currentArtist.ifBlank { currentAlbum })
            .setSubText(if (currentAlbum.isNotBlank() && currentAlbum != currentArtist) currentAlbum else "G MUSIC")
            .setLargeIcon(currentArtwork)
            .setContentIntent(contentIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(currentIsPlaying)
            .setShowWhen(false)
            .addAction(android.R.drawable.ic_media_previous, "Precedente", prevPending)
            .addAction(playPauseIcon, playPauseLabel, playPausePending)
            .addAction(android.R.drawable.ic_media_next, "Successiva", nextPending)
            .setStyle(
                MediaStyle()
                    .setMediaSession(mediaSession.sessionToken)
                    .setShowActionsInCompactView(0, 1, 2)
            )
            .build()
    }

    private fun createChannelIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Riproduzione G MUSIC",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Controlli lettore musicale e blocco schermo"
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun requestAudioFocusIfNeeded() {
        if (hasAudioFocus) return
        val granted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setOnAudioFocusChangeListener(focusListener)
                .setWillPauseWhenDucked(false)
                .build()
            audioFocusRequest = req
            audioManager.requestAudioFocus(req) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                focusListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
            ) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        }
        hasAudioFocus = granted
    }

    private fun releaseAudioFocus() {
        if (!hasAudioFocus) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        } else {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus(focusListener)
        }
        hasAudioFocus = false
    }

    private fun acquireWakeLock() {
        val wl = wakeLock ?: return
        if (!wl.isHeld) {
            try { wl.acquire(60 * 60 * 1000L) } catch (_: Throwable) {}
        }
    }

    private fun releaseWakeLock() {
        val wl = wakeLock ?: return
        if (wl.isHeld) {
            try { wl.release() } catch (_: Throwable) {}
        }
    }

    private fun stopForegroundCompat() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
    }
}
