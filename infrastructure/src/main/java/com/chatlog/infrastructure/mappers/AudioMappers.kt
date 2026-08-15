package com.chatlog.infrastructure.mappers

import android.net.Uri
import android.util.Log
import com.chatlog.domain.models.AudioAlbumDomain
import com.chatlog.domain.models.AudioDomain
import com.chatlog.infrastructure.models.AudioAlbumInfrastructure
import com.chatlog.infrastructure.models.AudioInfrastructure
import com.chatlog.infrastructure.storage.room.entities.AudioAlbumEntity
import com.chatlog.infrastructure.storage.room.entities.AudioEntity
import com.chatlog.infrastructure.storage.room.relations.AudioWithAlbum
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import androidx.core.net.toUri


fun AudioInfrastructure.toDomain(): AudioDomain {
    return AudioDomain(
        id = this.id,
        title = this.title,
        duration = this.duration,
        isPlaying = false,
        isOnPause = false,
        isInFavourites = this.isInFavourites,
        artist = this.artist,
        uri = this.uri.toString(),
        albumId = this.albumId,
        album = this.album?.toDomain()
    )
}

fun AudioInfrastructure.toEntity(): AudioEntity {
    return AudioEntity(
        title = this.title,
        duration = this.duration,
        isInFavourites = this.isInFavourites,
        artist = this.artist,
        id = this.id,
        uri = this.uri.toString(),
        albumId = this.albumId
    )
}

fun AudioDomain.toInfrastructureAudio(): AudioInfrastructure {
    return AudioInfrastructure(
        id = this.id,
        title = this.title,
        duration = this.duration,
        isInFavourites = this.isInFavourites,
        artist = this.artist,
        uri = this.uri.toUri(),
        albumId = this.albumId,
        album = this.album?.toInfrastructureAlbum()
    )
}

fun AudioWithAlbum.toInfrastructure(): AudioInfrastructure {
    return AudioInfrastructure(
        id = this.audio.id,
        title = this.audio.title,
        duration = this.audio.duration,
        isInFavourites = this.audio.isInFavourites,
        artist = this.audio.artist,
        uri = this.audio.uri.toUri(),
        albumId = this.album?.id,
        album = this.album?.let {
            AudioAlbumInfrastructure(
                id = this.album.id,
                title = this.album.title,
                imageUri = this.album.imageUri?.toUri()
            )
        },
    )
}

fun AudioAlbumDomain.toInfrastructureAlbum(): AudioAlbumInfrastructure {
    return AudioAlbumInfrastructure(
        id = this.id,
        title = this.title,
        imageUri = this.imageUri?.toUri()
    )
}

fun AudioAlbumInfrastructure.toDomain(): AudioAlbumDomain {
    return AudioAlbumDomain(
        id = this.id,
        title = this.title,
        imageUri = this.imageUri?.toString()
    )
}

fun AudioAlbumInfrastructure.toEntityAlbum(): AudioAlbumEntity {
    return AudioAlbumEntity(
        id = this.id,
        title = this.title,
        imageUri = this.imageUri?.toString()
    )
}

fun List<AudioWithAlbum>.toInfrastructure(): List<AudioInfrastructure> {
    return this.map { it.toInfrastructure() }
}

fun List<AudioInfrastructure>.toDomain(): List<AudioDomain> {
    return this.map { it.toDomain() }
}

fun List<AudioDomain>.toInfrastructureAudio(): List<AudioInfrastructure> {
    return this.map { it.toInfrastructureAudio() }
}
fun List<AudioInfrastructure>.toEntityAudio(): List<AudioEntity> {
    return this.map { it.toEntity() }
}

fun List<AudioAlbumDomain>.toInfrastructureAlbum(): List<AudioAlbumInfrastructure> {
    return this.map { it.toInfrastructureAlbum() }
}

fun List<AudioAlbumInfrastructure>.toEntityAlbumList(): List<AudioAlbumEntity> {
    return this.map { it.toEntityAlbum() }
}

fun Flow<List<AudioWithAlbum>>.toInfrastructure(): Flow<List<AudioInfrastructure>> {
    return this.map { audioWithAlbums ->
        audioWithAlbums.map { audioWithAlbum ->
            audioWithAlbum.toInfrastructure()
        }
    }
}

fun Flow<List<AudioInfrastructure>>.toDomain(): Flow<List<AudioDomain>> {
    return this.map { audioWithAlbums ->
        audioWithAlbums.map { audioWithAlbum ->
            audioWithAlbum.toDomain()
        }
    }
}