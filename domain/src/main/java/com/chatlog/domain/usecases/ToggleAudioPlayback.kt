package com.chatlog.domain.usecases

import com.chatlog.domain.AudioPlayer
import com.chatlog.domain.Lists
import com.chatlog.domain.logger.Logger
import com.chatlog.domain.models.AudioDomain
import com.chatlog.domain.util.IsFileAvailableByUri

class ToggleAudioPlayback(private val audioPlayer: AudioPlayer, private val isFileAvailableByUri: IsFileAvailableByUri, private val logger: Logger) {
    operator fun invoke(
        onDeviceList: List<AudioDomain>,
        favoritesList: List<AudioDomain>,
        selectedAudio: AudioDomain,
        currentListType: Lists,
        onError: () -> Unit,
        isOnTrackEnded: Boolean,
        currentTrackNotInPlaylist: Boolean): Triple<List<AudioDomain>, List<AudioDomain>, AudioDomain?> {
        var currentTrack: AudioDomain? = null
        val updatedOnDeviceList = onDeviceList.map { audio ->
            if (audio.id == selectedAudio.id) {
                if(!isFileAvailableByUri(audio.uri)) {
                    onError()
                    return@map audio.copy(isPlaying = true, isOnPause = false)
                }
                val willPlay = if(isOnTrackEnded &&
                    (if(currentListType == Lists.ON_DEVICE) onDeviceList.size
                    else favoritesList.size) == 1 && !currentTrackNotInPlaylist) audio.isPlaying else !audio.isPlaying
                val willBeOnPause = audio.isPlaying && !isOnTrackEnded
                val wasOnPause = audio.isOnPause

                if (willPlay && wasOnPause) {
                    audioPlayer.play(audio)
                } else if (willPlay) {
                    audioPlayer.prepare(audio)
                    audioPlayer.play(audio)
                } else if(willBeOnPause) {
                    audioPlayer.pause(audio)
                }

                val track = audio.copy(isPlaying = willPlay, isOnPause = willBeOnPause)
                currentTrack = track
                track
            } else {
                audio.copy(isPlaying = false, isOnPause = false)
            }
        }
        val updatedFavouritesList = favoritesList.map { audio ->
            if(audio.id == currentTrack?.id) {
                currentTrack!!.copy()
            } else {
                audio.copy(isPlaying = false, isOnPause = false)
            }
        }
        return Triple(updatedOnDeviceList, updatedFavouritesList, currentTrack)
    }
}