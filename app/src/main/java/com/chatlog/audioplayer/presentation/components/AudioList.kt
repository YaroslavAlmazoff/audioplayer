package com.chatlog.audioplayer.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chatlog.audioplayer.presentation.MainViewModel
import com.chatlog.domain.models.AudioDomain

@Composable fun AudioList(audios: List<AudioDomain>, viewModel: MainViewModel = viewModel()) {
    LazyColumn(modifier = Modifier.padding(bottom = 50.dp)) {
        items(audios) { audio ->
            AudioItem(
                audio,
                onAudioClick = { viewModel.onAudioClick(audio) },
                onToggleFavouriteClick = { viewModel.onToggleFavouriteClick(audio) },
                cropTrackTitle = {viewModel.cropTrackTitle(audio.title)}
            )
        }
    }
}