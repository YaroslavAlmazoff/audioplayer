package com.chatlog.infrastructure.storage

import com.chatlog.infrastructure.models.AudioAlbumInfrastructure
import com.chatlog.infrastructure.models.AudioInfrastructure
import kotlinx.coroutines.flow.Flow

interface DB {
    fun getAudios(): Flow<List<AudioInfrastructure>>
    fun getFavouriteAudios(): Flow<List<AudioInfrastructure>>
    suspend fun getAudiosOnce():List<AudioInfrastructure>
    suspend fun addAudios(audioList: List<AudioInfrastructure>)
    suspend fun addAudioAlbums(albumList: List<AudioAlbumInfrastructure>): List<Long>
    suspend fun updateAudio(audio: AudioInfrastructure)
    suspend fun deleteAudios(audioList: List<AudioInfrastructure>)
}