package com.chatlog.infrastructure

import com.chatlog.domain.AudioRepository
import com.chatlog.domain.models.AudioAlbumDomain
import com.chatlog.domain.models.AudioDomain
import com.chatlog.infrastructure.mappers.toDomain
import com.chatlog.infrastructure.mappers.toInfrastructureAlbum
import com.chatlog.infrastructure.mappers.toInfrastructureAudio
import com.chatlog.infrastructure.storage.DB
import com.chatlog.infrastructure.storage.ExternalStorage
import kotlinx.coroutines.flow.Flow

class AudioRepositoryImpl(private val externalStorage: ExternalStorage, private val db: DB): AudioRepository {
    override fun getAudiosFromExternalStorage(): Flow<List<AudioDomain>> {
        return externalStorage.getAudios().toDomain()
    }

    override fun getAudiosFromDB(): Flow<List<AudioDomain>> {
        return db.getAudios().toDomain()
    }

    override fun getFavouriteAudios(): Flow<List<AudioDomain>> {
        return db.getFavouriteAudios().toDomain()
    }

    override suspend fun getAudiosFromExternalStorageOnce(): List<AudioDomain> {
        return externalStorage.getAudiosOnce().toDomain()
    }

    override suspend fun getAudiosFromDBOnce(): List<AudioDomain> {
        return db.getAudiosOnce().toDomain()
    }

    override suspend fun addAudiosToDB(audioList: List<AudioDomain>) {
        db.addAudios(audioList.toInfrastructureAudio())
    }

    override suspend fun addAudioAlbumsToDB(albumList: List<AudioAlbumDomain>): List<Long> {
        return db.addAudioAlbums(albumList.toInfrastructureAlbum())
    }

    override suspend fun updateAudioInDB(audio: AudioDomain) {
        db.updateAudio(audio.toInfrastructureAudio())
    }

    override suspend fun deleteAudiosFromDB(audioList: List<AudioDomain>) {
        db.deleteAudios(audioList.toInfrastructureAudio())
    }
}