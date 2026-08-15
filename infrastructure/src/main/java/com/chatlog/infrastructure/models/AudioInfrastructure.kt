package com.chatlog.infrastructure.models

import android.net.Uri

data class AudioInfrastructure(
    val id: Long?,
    val title: String,
    val duration: Long,
    val isInFavourites: Boolean,
    val artist: String?,
    val uri: Uri,
    val album: AudioAlbumInfrastructure?,
    val albumId: Long?,
)

