package com.chatlog.infrastructure.storage.room.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "album_table")
data class AudioAlbumEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long?,
    val title: String,
    val imageUri: String?
)