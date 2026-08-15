package com.chatlog.infrastructure.storage.room

import androidx.room.*
import com.chatlog.infrastructure.storage.room.relations.AudioWithAlbum
import com.chatlog.infrastructure.storage.room.entities.AudioAlbumEntity
import com.chatlog.infrastructure.storage.room.entities.AudioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AudioDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAudios(audioList: List<AudioEntity>)

    @Transaction
    @Query("SELECT * FROM audio_table")
    suspend fun getAllOnce(): List<AudioWithAlbum>

    @Delete
    suspend fun deleteAudio(audioList: List<AudioEntity>)

    @Insert
    suspend fun insertAlbums(albumList: List<AudioAlbumEntity>): List<Long>

    @Update
    suspend fun updateAudio(audio: AudioEntity)

    @Transaction
    @Query("SELECT * FROM audio_table")
    fun getAllAudio(): Flow<List<AudioWithAlbum>>

    @Query("SELECT * FROM audio_table WHERE isInFavourites = 1")
    fun getFavouriteAudio(): Flow<List<AudioWithAlbum>>
}