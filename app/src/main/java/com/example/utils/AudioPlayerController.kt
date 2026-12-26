package com.example.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AudioTrackItem(
    val id: Long,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val uri: Uri,
    val path: String
)

data class PlaybackState(
    val currentTrack: AudioTrackItem? = null,
    val isPlaying: Boolean = false
)

/**
 * Shared MediaPlayer controller used by both the built-in File Manager Music tab
 * and the desktop Media Player widget.
 */
object AudioPlayerController {
    private var mediaPlayer: MediaPlayer? = null
    private var playlist: List<AudioTrackItem> = emptyList()

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    fun setPlaylist(tracks: List<AudioTrackItem>) {
        playlist = tracks
    }

    fun playTrack(context: Context, track: AudioTrackItem, tracks: List<AudioTrackItem> = playlist) {
        if (tracks.isNotEmpty()) playlist = tracks
        releasePlayer()
        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(context, track.uri)
                setOnCompletionListener {
                    playNext(context)
                }
                prepare()
                start()
            }
            _state.value = PlaybackState(currentTrack = track, isPlaying = true)
        } catch (_: Exception) {
            _state.value = PlaybackState(currentTrack = track, isPlaying = false)
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        try {
            if (mp.isPlaying) {
                mp.pause()
                _state.value = _state.value.copy(isPlaying = false)
            } else {
                mp.start()
                _state.value = _state.value.copy(isPlaying = true)
            }
        } catch (_: Exception) {
        }
    }

    fun playNext(context: Context) {
        if (playlist.isEmpty()) return
        val currentIdx = playlist.indexOfFirst { it.id == _state.value.currentTrack?.id }
        val nextIdx = if (currentIdx < 0) 0 else (currentIdx + 1) % playlist.size
        playTrack(context, playlist[nextIdx], playlist)
    }

    fun playPrevious(context: Context) {
        if (playlist.isEmpty()) return
        val currentIdx = playlist.indexOfFirst { it.id == _state.value.currentTrack?.id }
        val prevIdx = if (currentIdx <= 0) playlist.lastIndex else currentIdx - 1
        playTrack(context, playlist[prevIdx], playlist)
    }

    fun stop() {
        releasePlayer()
        _state.value = PlaybackState(currentTrack = null, isPlaying = false)
    }

    private fun releasePlayer() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }
}
