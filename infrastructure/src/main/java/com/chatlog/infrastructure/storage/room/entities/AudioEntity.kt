package com.chatlog.infrastructure.storage.room.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.chatlog.infrastructure.models.AudioAlbumInfrastructure

@Entity(tableName = "audio_table")
data class AudioEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long?,
    val title: String,
    val duration: Long,
    val isInFavourites: Boolean,
    val uri: String,
    val artist: String?,
    val albumId: Long?
)