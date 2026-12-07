package com.example.notifications

import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.data.remote.QuranRepository
import com.example.domain.model.QuranReciter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class QuranAudioErrorType {
    OFFLINE_AUDIO_MISSING,
    PLAYBACK_FAILED
}

data class QuranAudioState(
    val activeGlobalAyah: Int? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val reciter: QuranReciter = QuranReciter.HANI_AR_RIFAI,
    val isOfflineFile: Boolean = false,
    val errorType: QuranAudioErrorType? = null
)

class QuranAudioPlayer(private val quranRepo: QuranRepository) {

    private var mediaPlayer: MediaPlayer? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var loadJob: Job? = null

    private val _state = MutableStateFlow(QuranAudioState())
    val state: StateFlow<QuranAudioState> = _state.asStateFlow()

    var onAyahCompleted: ((Int) -> Unit)? = null
    var onAyahCached: (() -> Unit)? = null

    fun playOrToggleAyah(
        globalAyahNumber: Int,
        reciter: QuranReciter = _state.value.reciter,
        offlineOnly: Boolean = false
    ) {
        val current = _state.value
        if (current.activeGlobalAyah == globalAyahNumber && current.reciter == reciter) {
            val mp = mediaPlayer
            if (mp != null && !current.isBuffering) {
                if (mp.isPlaying) {
                    mp.pause()
                    _state.value = current.copy(isPlaying = false, errorType = null)
                } else {
                    mp.start()
                    _state.value = current.copy(isPlaying = true, errorType = null)
                }
                return
            }
        }
        startAyah(globalAyahNumber, reciter, offlineOnly)
    }

    fun playFreshAyah(
        globalAyahNumber: Int,
        reciter: QuranReciter = _state.value.reciter,
        offlineOnly: Boolean = false
    ) {
        startAyah(globalAyahNumber, reciter, offlineOnly)
    }

    private fun startAyah(
        globalAyahNumber: Int,
        reciter: QuranReciter,
        offlineOnly: Boolean
    ) {
        loadJob?.cancel()
        releasePlayer()

        val cachedFile = quranRepo.getCachedAudioFile(reciter, globalAyahNumber)
        if (cachedFile != null) {
            playDataSource(
                source = cachedFile.absolutePath,
                globalAyahNumber = globalAyahNumber,
                reciter = reciter,
                isOfflineFile = true
            )
            return
        }

        if (offlineOnly) {
            _state.value = QuranAudioState(
                activeGlobalAyah = null,
                isPlaying = false,
                isBuffering = false,
                reciter = reciter,
                isOfflineFile = false,
                errorType = QuranAudioErrorType.OFFLINE_AUDIO_MISSING
            )
            return
        }

        _state.value = QuranAudioState(
            activeGlobalAyah = globalAyahNumber,
            isPlaying = false,
            isBuffering = true,
            reciter = reciter,
            isOfflineFile = false,
            errorType = null
        )

        loadJob = scope.launch {
            val downloaded = runCatching {
                quranRepo.downloadSingleAyahAudio(reciter, globalAyahNumber)
            }.getOrNull()

            if (downloaded != null && downloaded.exists() && downloaded.length() > 100L) {
                onAyahCached?.invoke()
                playDataSource(
                    source = downloaded.absolutePath,
                    globalAyahNumber = globalAyahNumber,
                    reciter = reciter,
                    isOfflineFile = true
                )
            } else {
                playDataSource(
                    source = QuranRepository.ayahAudioUrl(globalAyahNumber, reciter),
                    globalAyahNumber = globalAyahNumber,
                    reciter = reciter,
                    isOfflineFile = false
                )
            }
        }
    }

    private fun playDataSource(
        source: String,
        globalAyahNumber: Int,
        reciter: QuranReciter,
        isOfflineFile: Boolean
    ) {
        releasePlayer()
        _state.value = QuranAudioState(
            activeGlobalAyah = globalAyahNumber,
            isPlaying = false,
            isBuffering = true,
            reciter = reciter,
            isOfflineFile = isOfflineFile,
            errorType = null
        )

        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(source)
                setOnPreparedListener { mp ->
                    mp.start()
                    _state.value = QuranAudioState(
                        activeGlobalAyah = globalAyahNumber,
                        isPlaying = true,
                        isBuffering = false,
                        reciter = reciter,
                        isOfflineFile = isOfflineFile,
                        errorType = null
                    )
                }
                setOnCompletionListener {
                    _state.value = _state.value.copy(isPlaying = false, isBuffering = false)
                    onAyahCompleted?.invoke(globalAyahNumber)
                }
                setOnErrorListener { _, _, _ ->
                    releasePlayer()
                    _state.value = QuranAudioState(
                        activeGlobalAyah = null,
                        isPlaying = false,
                        isBuffering = false,
                        reciter = reciter,
                        isOfflineFile = false,
                        errorType = QuranAudioErrorType.PLAYBACK_FAILED
                    )
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (_: Exception) {
            releasePlayer()
            _state.value = QuranAudioState(
                activeGlobalAyah = null,
                isPlaying = false,
                isBuffering = false,
                reciter = reciter,
                isOfflineFile = false,
                errorType = QuranAudioErrorType.PLAYBACK_FAILED
            )
        }
    }

    fun clearError() {
        if (_state.value.errorType != null) {
            _state.value = _state.value.copy(errorType = null)
        }
    }

    fun stop() {
        loadJob?.cancel()
        releasePlayer()
        _state.value = _state.value.copy(
            activeGlobalAyah = null,
            isPlaying = false,
            isBuffering = false,
            isOfflineFile = false,
            errorType = null
        )
    }

    fun destroy() {
        stop()
        scope.cancel()
    }

    private fun releasePlayer() {
        mediaPlayer?.let { mp ->
            runCatching {
                if (mp.isPlaying) mp.stop()
                mp.reset()
                mp.release()
            }
        }
        mediaPlayer = null
    }
}
