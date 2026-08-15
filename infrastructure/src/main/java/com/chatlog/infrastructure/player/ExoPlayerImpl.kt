package com.chatlog.infrastructure.player

import androidx.media3.common.MediaItem
import com.chatlog.infrastructure.models.AudioInfrastructure
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.common.Player
import javax.inject.Inject

class ExoPlayerImpl @Inject constructor(
    private val exoPlayer: ExoPlayer,
) : IPlayer {
    private var onTrackEndCallback: (() -> Unit)? = null

    init {
        exoPlayer.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    onTrackEndCallback!!.invoke()
                }
            }
        })
    }

    override fun prepare(audio: AudioInfrastructure) {
        val mediaItem = MediaItem.fromUri(audio.uri)
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
    }

    override fun play(audio: AudioInfrastructure) {
        exoPlayer.play()
    }

    override fun pause(audio: AudioInfrastructure) {
        exoPlayer.pause()
    }

    override fun stop() {
        exoPlayer.stop()
    }

    override fun release() {
        exoPlayer.release()
    }

    override fun setOnTrackEndCallback(callback: () -> Unit) {
        onTrackEndCallback = callback
    }
}