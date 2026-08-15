package com.chatlog.domain.usecases

import com.chatlog.domain.AudioRepository
import com.chatlog.domain.logger.Logger
import com.chatlog.domain.util.ExtractArtist
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.count
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.withContext

class Init(
    private val audioRepository: AudioRepository,
    private val extractArtist: ExtractArtist,
    private val logger: Logger
) {
    suspend operator fun invoke() = withContext(Dispatchers.IO) {
        val dbList = audioRepository.getAudiosFromDBOnce()
        val deviceList = audioRepository.getAudiosFromExternalStorageOnce()

        val processed = deviceList.map { audio ->
            if(audio.artist == "<unknown>") {
                val (title, artist) = extractArtist(audio.title)
                audio.copy(title = title, artist = artist)
            } else audio
        }
            .filter { it.artist != null }

        val dbUris = dbList.map { it.uri }.toSet()
        val deviceUris = processed.map { it.uri }.toSet()

        val newAudios = processed.filter { it.uri !in dbUris }
        val deletedAudios = dbList.filter { it.uri !in deviceUris }

        if(newAudios.isNotEmpty()) {
            val albums = newAudios.mapNotNull { it.album }
            val albumIds = audioRepository.addAudioAlbumsToDB(albums)

            val updatedNewAudios = newAudios.mapIndexed { i, audio -> audio.copy(albumId = albumIds[i]) }
            audioRepository.addAudiosToDB(updatedNewAudios)
        }

        if(deletedAudios.isNotEmpty()) {
            audioRepository.deleteAudiosFromDB(deletedAudios)
        }
    }
}