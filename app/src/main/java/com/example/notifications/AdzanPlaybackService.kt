package com.example.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.R
import com.example.domain.model.AdzanSoundOption
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class AdzanPlaybackService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var player: MediaPlayer? = null
    private var focusRequest: AudioFocusRequest? = null
    private var audioManager: AudioManager? = null
    private var notifId: Int = NOTIFICATION_ID
    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        // Never pause or duck adzan because of a transient notification focus change.
        // The exclusive alarm focus is held until playback completes or the user stops it.
        if (change == AudioManager.AUDIOFOCUS_LOSS) stopPlayback()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopPlayback()
            return START_NOT_STICKY
        }
        val id = intent?.getStringExtra(EXTRA_SOUND_ID)
        val sound = AdzanSoundOption.entries.firstOrNull { it.id == id }
        if (sound == null) {
            stopSelf()
            return START_NOT_STICKY
        }
        notifId = intent.getIntExtra(EXTRA_NOTIF_ID, NOTIFICATION_ID)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Adzan sedang berkumandang"
        val body = intent.getStringExtra(EXTRA_BODY) ?: "Tekan Stop Adzan untuk menghentikan suara."
        startForeground(notifId, buildNotification(title, body))
        requestExclusiveAudioFocus()
        scope.launch {
            val source = sound.remoteUrl?.let { url ->
                val key = "adzan_${sound.id}"
                (AdzanAudioPlayer.getCachedAudioFile(applicationContext, key)
                    ?: AdzanAudioPlayer.prefetchAudioFile(applicationContext, key, url))
                    ?.absolutePath
            }
            kotlinx.coroutines.withContext(Dispatchers.Main) {
                if (sound.remoteUrl != null && source == null) {
                    playRaw(sound)
                } else {
                    playSource(sound, source)
                }
            }
        }
        return START_NOT_STICKY
    }

    private fun requestExclusiveAudioFocus() {
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE)
                .setAudioAttributes(attrs)
                .setAcceptsDelayedFocusGain(false)
                .setWillPauseWhenDucked(true)
                .setOnAudioFocusChangeListener(focusListener)
                .build()
            focusRequest = request
            audioManager?.requestAudioFocus(request)
        } else {
            @Suppress("DEPRECATION")
            audioManager?.requestAudioFocus(focusListener, AudioManager.STREAM_ALARM, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE)
        }
    }

    private fun playSource(sound: AdzanSoundOption, source: String?) {
        if (source == null) {
            playRaw(sound)
            return
        }
        runCatching {
            MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(source)
                setOnPreparedListener { it.start() }
                setOnCompletionListener { stopPlayback() }
                setOnErrorListener { _, _, _ ->
                    playRaw(sound)
                    true
                }
                player = this
                prepareAsync()
            }
        }.onFailure { playRaw(sound) }
    }

    private fun playRaw(sound: AdzanSoundOption) {
        runCatching {
            MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(
                    this@AdzanPlaybackService,
                    android.net.Uri.parse("android.resource://$packageName/${sound.rawResId}")
                )
                setOnPreparedListener { it.start() }
                setOnCompletionListener { stopPlayback() }
                setOnErrorListener { _, _, _ ->
                    stopPlayback()
                    true
                }
                player = this
                prepareAsync()
            }
        }.onFailure { stopPlayback() }
    }

    private fun buildNotification(title: String, body: String): Notification {
        val stopIntent = Intent(this, StopAdzanReceiver::class.java).apply {
            action = NotificationScheduler.ACTION_STOP_ADZAN
            putExtra(NotificationScheduler.EXTRA_NOTIF_ID, notifId)
        }
        val stopPending = PendingIntent.getBroadcast(
            this, notifId + 10_000, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val openIntent = packageManager.getLaunchIntentForPackage(packageName)
        val contentPending = openIntent?.let {
            PendingIntent.getActivity(this, notifId, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
        return NotificationCompat.Builder(this, NotificationScheduler.channelIdForAdzanSound(AdzanSoundOption.MAKKAH))
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(contentPending)
            .addAction(0, getString(R.string.quran_stop_audio), stopPending)
            .build()
    }

    private fun stopPlayback() {
        runCatching { player?.setOnCompletionListener(null); player?.stop(); player?.release() }
        player = null
        audioManager?.let { manager ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { manager.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                manager.abandonAudioFocus(focusListener)
            }
        }
        focusRequest = null
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(notifId)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        runCatching { player?.release() }
        player = null
        audioManager?.let { manager ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { manager.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                manager.abandonAudioFocus(focusListener)
            }
        }
        focusRequest = null
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val ACTION_PLAY = "com.winsmediatama.adzantime.PLAY_ADZAN"
        private const val ACTION_STOP = "com.winsmediatama.adzantime.STOP_ADZAN_SERVICE"
        private const val EXTRA_SOUND_ID = "service_sound_id"
        private const val EXTRA_TITLE = "service_title"
        private const val EXTRA_BODY = "service_body"
        private const val EXTRA_NOTIF_ID = "service_notif_id"
        private const val NOTIFICATION_ID = 2999

        fun start(context: Context, notifId: Int, title: String, body: String, soundId: String) {
            val intent = Intent(context, AdzanPlaybackService::class.java).apply {
                action = ACTION_PLAY
                putExtra(EXTRA_NOTIF_ID, notifId)
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_BODY, body)
                putExtra(EXTRA_SOUND_ID, soundId)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent)
            else context.startService(intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, AdzanPlaybackService::class.java))
        }
    }
}
