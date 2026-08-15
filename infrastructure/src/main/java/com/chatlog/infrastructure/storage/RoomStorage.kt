package com.chatlog.infrastructure.storage

import android.util.Log
import com.chatlog.infrastructure.mappers.toEntity
import com.chatlog.infrastructure.mappers.toEntityAlbum
import com.chatlog.infrastructure.mappers.toEntityAlbumList
import com.chatlog.infrastructure.mappers.toEntityAudio
import com.chatlog.infrastructure.mappers.toInfrastructure
import com.chatlog.infrastructure.models.AudioAlbumInfrastructure
import com.chatlog.infrastructure.models.AudioInfrastructure
import com.chatlog.infrastructure.storage.room.AudioDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomStorage(private val dao: AudioDao): DB {
    override fun getAudios(): Flow<List<AudioInfrastructure>> {
        return dao.getAllAudio().toInfrastructure()
    }

    override fun getFavouriteAudios(): Flow<List<AudioInfrastructure>> {
        return dao.getFavouriteAudio().toInfrastructure()
    }

    override suspend fun getAudiosOnce(): List<AudioInfrastructure> {
        return dao.getAllOnce().toInfrastructure()
    }

    override suspend fun addAudios(audioList: List<AudioInfrastructure>) {
        dao.insertAudios(audioList.toEntityAudio())
    }

    override suspend fun addAudioAlbums(albumList: List<AudioAlbumInfrastructure>): List<Long> {
        return dao.insertAlbums(albumList.toEntityAlbumList())
    }

    override suspend fun updateAudio(audio: AudioInfrastructure) {
        dao.updateAudio(audio.toEntity())
    }

    override suspend fun deleteAudios(audioList: List<AudioInfrastructure>) {
        dao.deleteAudio(audioList.toEntityAudio())
    }
}