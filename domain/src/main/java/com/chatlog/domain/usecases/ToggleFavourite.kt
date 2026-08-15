package com.chatlog.domain.usecases

import com.chatlog.domain.AudioRepository
import com.chatlog.domain.models.AudioDomain

class ToggleFavourite(private val audioRepository: AudioRepository) {
    suspend operator fun invoke(audio: AudioDomain) {
        audioRepository.updateAudioInDB(audio.copy(isInFavourites = !audio.isInFavourites))
    }
}