package com.chatlog.audioplayer.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatlog.domain.AudioPlayer
import com.chatlog.domain.AudioRepository
import com.chatlog.domain.Lists
import com.chatlog.domain.models.AudioDomain
import com.chatlog.domain.usecases.Init
import com.chatlog.domain.usecases.ToggleAudioPlayback
import com.chatlog.domain.usecases.ToggleFavourite
import com.chatlog.domain.util.IsFileAvailableByUri
import com.chatlog.audioplayer.R
import com.chatlog.audioplayer.util.CropString
import com.chatlog.audioplayer.util.SingleEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor (
    private val player: AudioPlayer,
    private val repository: AudioRepository,
    private val init: Init,
    private val toggleAudioPlayback: ToggleAudioPlayback,
    private val toggleFavourite: ToggleFavourite,
    private val isFileAvailableByUri: IsFileAvailableByUri
): ViewModel() {
    companion object {
        const val MAX_TRACK_TITLE_LENGTH = 27
    }

    private val _audioOnDeviceList = MutableStateFlow<List<AudioDomain>>(emptyList())
    val audioOnDeviceList: StateFlow<List<AudioDomain>> = _audioOnDeviceList

    private val _audioFavouritesList = MutableStateFlow<List<AudioDomain>>(emptyList())
    val audioFavouritesList: StateFlow<List<AudioDomain>> = _audioFavouritesList

    private val _permissionRequired = MutableStateFlow(false)
    val permissionRequired: StateFlow<Boolean> = _permissionRequired

    private val _toastError = MutableStateFlow<SingleEvent<Int>?>(null)
    val toastError: StateFlow<SingleEvent<Int>?> = _toastError

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _isInitializing = MutableStateFlow(true)
    val isInitializing: StateFlow<Boolean> = _isInitializing

    private var currentTrackIndex = -1
    private var currentTrack: AudioDomain? = null
    private var currentListType: Lists = Lists.ON_DEVICE
    private var playlist: List<AudioDomain> = emptyList()

    init {
        player.setOnTrackEndCallback {
            onTrackEnded()
        }
    }

    fun checkPermissions(isPermissionGranted: Boolean) {
        if (isPermissionGranted) {
            loadData()
        } else {
            _permissionRequired.value = true
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            init()
            _isInitializing.value = false
        }
        viewModelScope.launch {
            repository.getAudiosFromDB()
                .onEach { list ->
                    onListCollect(list, Lists.ON_DEVICE)
                    if(_isLoading.value) playlist = list
                    _isLoading.value = false
                }
                .launchIn(this)
        }
        viewModelScope.launch {
            repository.getFavouriteAudios()
                .onEach { list ->
                    onListCollect(list, Lists.FAVOURITES)
                }
                .launchIn(this)
        }
    }

    fun setListType(listType: Lists) {
        currentListType = listType
        playlist = getList(currentListType)
    }

    fun onAudioClick(clickedAudio: AudioDomain) {
        currentTrackIndex = getList(currentListType).indexOf(clickedAudio)
        togglePlayPause(clickedAudio)
    }

    fun onToggleFavouriteClick(audio: AudioDomain) {
        viewModelScope.launch {
            toggleFavourite(audio)
        }
    }

    private fun onTrackEnded() {
        if(currentTrack != null) {
            val currentList = getList(currentListType)
            val onDeviceList = getList(Lists.ON_DEVICE)
            val index = getCurrentTrackIndexFromList(currentList)
            val onDeviceIndex = getCurrentTrackIndexFromList(onDeviceList)
            currentTrackIndex = if(playlist.find { it.id == currentTrack?.id } == null) {
                playlist = onDeviceList
                val idx = if(onDeviceIndex in onDeviceList.indices) onDeviceIndex else 0
                togglePlayPause(onDeviceList[idx], isOnTrackEnded = true, currentTrackNotInPlaylist = true)
                idx
            } else if(index in playlist.indices && currentList.isNotEmpty()) {
                togglePlayPause(playlist[index], isOnTrackEnded = true)
                index
            } else if((index == currentList.size && currentList.isNotEmpty()) || playlist.size == 1) {
                togglePlayPause(playlist[0], isOnTrackEnded = true)
                0
            } else 0
        } else {
            viewModelScope.launch {
                repository.deleteAudiosFromDB(getList(Lists.ON_DEVICE).filter { audio -> !isFileAvailableByUri(audio.uri) })
            }
        }
    }

    private fun getCurrentTrackIndexFromList(list: List<AudioDomain>): Int {
        return list.indexOf(list.find {it.id == currentTrack?.id}) + 1
    }

    private fun onListCollect(audioList: List<AudioDomain>, listType: Lists) {
        val updatedList = if(currentTrack != null) {
            audioList.map {
                if(it.id == currentTrack?.id) {
                    return@map it.copy(isPlaying = currentTrack!!.isPlaying, isOnPause = currentTrack!!.isOnPause)
                } else it
            }
        } else audioList
        if(listType == Lists.ON_DEVICE) {
            updateLists(updatedOnDeviceList = updatedList)
        } else {
            updateLists(updatedFavouritesList = updatedList)
        }
    }

    private fun togglePlayPause(
        audio: AudioDomain,
        isOnTrackEnded: Boolean? = false,
        currentTrackNotInPlaylist: Boolean? = false) {
        val triple = toggleAudioPlayback(
            getList(Lists.ON_DEVICE),
            getList(Lists.FAVOURITES),
            audio,
            currentListType,
            {
                _toastError.value = SingleEvent(R.string.play_error)
            },
            isOnTrackEnded == true,
            currentTrackNotInPlaylist == true)
        updateLists(updatedOnDeviceList = triple.first, updatedFavouritesList = triple.second)
        currentTrack = triple.third
    }

    private fun getList(listType: Lists): List<AudioDomain> {
        return if(listType == Lists.ON_DEVICE)
            _audioOnDeviceList.value
        else
            _audioFavouritesList.value
    }

    private fun updateLists(
        updatedOnDeviceList: List<AudioDomain>? = null,
        updatedFavouritesList: List<AudioDomain>? = null) {
        if (updatedOnDeviceList != null) {
            _audioOnDeviceList.value = updatedOnDeviceList
            if(currentListType == Lists.ON_DEVICE) playlist = updatedOnDeviceList
        }
        if (updatedFavouritesList != null) {
            _audioFavouritesList.value = updatedFavouritesList
            if(currentListType == Lists.FAVOURITES) playlist = updatedFavouritesList
        }
    }

    fun cropTrackTitle(title: String): String {
        return CropString(title, MAX_TRACK_TITLE_LENGTH)
    }

    override fun onCleared() {
        super.onCleared()
        player.release()
    }
}