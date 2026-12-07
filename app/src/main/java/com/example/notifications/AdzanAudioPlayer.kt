package com.example.notifications

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.annotation.RawRes
import com.example.domain.model.AdzanSoundOption
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

class AdzanAudioPlayer(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var loadJob: Job? = null

    private val _playingId = MutableStateFlow<String?>(null)
    val playingId: StateFlow<String?> = _playingId.asStateFlow()

    fun togglePlay(
        id: String,
        @RawRes rawResId: Int,
        remoteUrl: String? = null,
        cacheKey: String = id
    ) {
        if (_playingId.value == id) {
            stop()
            return
        }
        stop()

        if (remoteUrl == null) {
            playRawResource(id, rawResId, usageAlarm = false)
            return
        }

        _playingId.value = id
        loadJob = scope.launch {
            val cachedFile = getCachedAudioFile(context, cacheKey)
                ?: prefetchAudioFile(context, cacheKey, remoteUrl)

            if (_playingId.value != id) return@launch

            if (cachedFile != null) {
                playPathOrUrl(
                    id = id,
                    source = cachedFile.absolutePath,
                    fallbackRawResId = rawResId,
                    usageAlarm = false
                )
            } else {
                playPathOrUrl(
                    id = id,
                    source = remoteUrl,
                    fallbackRawResId = rawResId,
                    usageAlarm = false
                )
            }
        }
    }

    fun togglePlaySound(sound: AdzanSoundOption, keyPrefix: String = "adzan") {
        togglePlay(
            id = "${keyPrefix}_${sound.id}",
            rawResId = sound.rawResId,
            remoteUrl = sound.remoteUrl,
            cacheKey = "adzan_${sound.id}"
        )
    }

    private fun playRawResource(id: String, @RawRes rawResId: Int, usageAlarm: Boolean) {
        try {
            val mp = MediaPlayer.create(context, rawResId)
            if (mp == null) {
                _playingId.value = null
                return
            }
            if (usageAlarm) {
                mp.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
            }
            mediaPlayer = mp
            _playingId.value = id
            mp.setOnCompletionListener {
                stop()
            }
            mp.start()
        } catch (_: Exception) {
            stop()
        }
    }

    private fun playPathOrUrl(
        id: String,
        source: String,
        @RawRes fallbackRawResId: Int,
        usageAlarm: Boolean
    ) {
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(if (usageAlarm) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(source)
                setOnPreparedListener { mp ->
                    if (_playingId.value == id) {
                        mp.start()
                    } else {
                        runCatching { mp.release() }
                    }
                }
                setOnCompletionListener {
                    stop()
                }
                setOnErrorListener { _, _, _ ->
                    runCatching { release() }
                    if (mediaPlayer === this) mediaPlayer = null
                    if (_playingId.value == id) {
                        playRawResource(id, fallbackRawResId, usageAlarm)
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
            _playingId.value = id
        } catch (_: Exception) {
            playRawResource(id, fallbackRawResId, usageAlarm)
        }
    }

    fun stop() {
        loadJob?.cancel()
        loadJob = null
        try {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
            _playingId.value = null
        }
    }

    companion object {
        private val httpClient: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true)
                .build()
        }

        private var alarmMediaPlayer: MediaPlayer? = null
        private val alarmScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        private fun adzanAudioDir(context: Context): File =
            File(context.filesDir, "adzan_audio").apply {
                if (!exists()) mkdirs()
            }

        fun getCachedAudioFile(context: Context, cacheKey: String): File? {
            val file = File(adzanAudioDir(context), "$cacheKey.mp3")
            return if (file.exists() && file.length() > 1000L) file else null
        }

        suspend fun prefetchAudioFile(
            context: Context,
            cacheKey: String,
            remoteUrl: String
        ): File? = withContext(Dispatchers.IO) {
            getCachedAudioFile(context, cacheKey)?.let { return@withContext it }

            val dir = adzanAudioDir(context)
            val outFile = File(dir, "$cacheKey.mp3")
            val tempFile = File(dir, "$cacheKey.mp3.tmp")

            val saved = runCatching {
                val request = Request.Builder()
                    .url(remoteUrl)
                    .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AdzanTime/1.0")
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@use false
                    val body = response.body ?: return@use false
                    val bytes = body.bytes()
                    if (bytes.size <= 1000) return@use false
                    tempFile.writeBytes(bytes)
                    if (outFile.exists()) outFile.delete()
                    tempFile.renameTo(outFile)
                }
            }.getOrDefault(false)

            if (saved && outFile.exists() && outFile.length() > 1000L) {
                outFile
            } else {
                if (tempFile.exists()) tempFile.delete()
                null
            }
        }

        suspend fun prefetchSound(context: Context, sound: AdzanSoundOption): File? {
            val url = sound.remoteUrl ?: return null
            return prefetchAudioFile(context, "adzan_${sound.id}", url)
        }

        fun playAlarmSound(context: Context, sound: AdzanSoundOption) {
            val appCtx = context.applicationContext
            alarmScope.launch {
                val url = sound.remoteUrl
                val source = if (url != null) {
                    val key = "adzan_${sound.id}"
                    (getCachedAudioFile(appCtx, key) ?: prefetchAudioFile(appCtx, key, url))?.absolutePath ?: url
                } else {
                    null
                }

                withContext(Dispatchers.Main.immediate) {
                    stopAlarmPlayback()
                    try {
                        val player = MediaPlayer().apply {
                            setAudioAttributes(
                                AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_ALARM)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                    .build()
                            )
                            if (source != null) {
                                setDataSource(source)
                                setOnPreparedListener { it.start() }
                                setOnCompletionListener { stopAlarmPlayback() }
                                setOnErrorListener { _, _, _ ->
                                    stopAlarmPlayback()
                                    playFallbackAlarmRaw(appCtx, sound.rawResId)
                                    true
                                }
                                prepareAsync()
                            } else {
                                release()
                                playFallbackAlarmRaw(appCtx, sound.rawResId)
                                return@withContext
                            }
                        }
                        alarmMediaPlayer = player
                    } catch (_: Exception) {
                        stopAlarmPlayback()
                        playFallbackAlarmRaw(appCtx, sound.rawResId)
                    }
                }
            }
        }

        private fun playFallbackAlarmRaw(context: Context, @RawRes rawResId: Int) {
            try {
                val mp = MediaPlayer.create(context, rawResId) ?: return
                mp.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                mp.setOnCompletionListener { stopAlarmPlayback() }
                alarmMediaPlayer = mp
                mp.start()
            } catch (_: Exception) {
                stopAlarmPlayback()
            }
        }

        fun stopAlarmPlayback() {
            runCatching {
                alarmMediaPlayer?.let { mp ->
                    if (mp.isPlaying) mp.stop()
                    mp.reset()
                    mp.release()
                }
            }
            alarmMediaPlayer = null
        }
    }
}
