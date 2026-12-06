package com.example.notifications

import android.content.Context
import android.media.MediaPlayer
import androidx.annotation.RawRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AdzanAudioPlayer(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null

    private val _playingId = MutableStateFlow<String?>(null)
    val playingId: StateFlow<String?> = _playingId.asStateFlow()

    fun togglePlay(id: String, @RawRes rawResId: Int) {
        if (_playingId.value == id) {
            stop()
            return
        }
        stop()
        try {
            val mp = MediaPlayer.create(context, rawResId)
            if (mp == null) {
                _playingId.value = null
                return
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

    fun stop() {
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
}
