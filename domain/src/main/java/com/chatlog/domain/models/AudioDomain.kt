package com.chatlog.domain.models

data class AudioDomain(
    val id: Long?,
    val title: String,
    val duration: Long,
    var isPlaying: Boolean,
    var isOnPause: Boolean,
    val isInFavourites: Boolean,
    val artist: String?,
    val uri: String,
    val album: AudioAlbumDomain?,
    val albumId: Long?,
)
