package com.chatlog.domain

import com.chatlog.domain.models.AudioAlbumDomain
import com.chatlog.domain.models.AudioDomain
import kotlinx.coroutines.flow.Flow

interface AudioRepository {
    fun getAudiosFromExternalStorage(): Flow<List<AudioDomain>>
    fun getAudiosFromDB(): Flow<List<AudioDomain>>
    fun getFavouriteAudios(): Flow<List<AudioDomain>>
    suspend fun getAudiosFromExternalStorageOnce(): List<AudioDomain>
    suspend fun getAudiosFromDBOnce(): List<AudioDomain>
    suspend fun addAudiosToDB(audioList: List<AudioDomain>)
    suspend fun addAudioAlbumsToDB(albumList: List<AudioAlbumDomain>): List<Long>
    suspend fun updateAudioInDB(audio: AudioDomain)
    suspend fun deleteAudiosFromDB(audioList: List<AudioDomain>)
}