package com.chatlog.infrastructure

import com.chatlog.domain.AudioPlayer
import com.chatlog.domain.models.AudioDomain
import com.chatlog.infrastructure.mappers.toInfrastructureAudio
import com.chatlog.infrastructure.models.AudioInfrastructure
import com.chatlog.infrastructure.player.IPlayer

class AudioPlayerImpl(private val player: IPlayer): AudioPlayer {
    override fun prepare(audio: AudioDomain) {
        player.prepare(audio.toInfrastructureAudio())
    }
    override fun play(audio: AudioDomain) {
        player.play(audio.toInfrastructureAudio())
    }

    override fun pause(audio: AudioDomain) {
        player.pause(audio.toInfrastructureAudio())
    }

    override fun stop() {
        player.stop()
    }

    override fun release() {
        player.release()
    }

    override fun setOnTrackEndCallback(callback: () -> Unit) {
        player.setOnTrackEndCallback(callback)
    }
}