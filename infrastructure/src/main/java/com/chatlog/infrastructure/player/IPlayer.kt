package com.chatlog.infrastructure.player

import com.chatlog.infrastructure.models.AudioInfrastructure

interface IPlayer {
    fun prepare(audio: AudioInfrastructure)
    fun play(audio: AudioInfrastructure)
    fun pause(audio: AudioInfrastructure)
    fun stop()
    fun release()
    fun setOnTrackEndCallback(callback: () -> Unit)
}