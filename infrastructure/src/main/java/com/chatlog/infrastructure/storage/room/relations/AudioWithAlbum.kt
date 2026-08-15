package com.chatlog.infrastructure.storage.room.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.chatlog.infrastructure.storage.room.entities.AudioAlbumEntity
import com.chatlog.infrastructure.storage.room.entities.AudioEntity

data class AudioWithAlbum(
    @Embedded val audio: AudioEntity,
    @Relation(
        parentColumn = "albumId",
        entityColumn = "id"
    )
    val album: AudioAlbumEntity?
)