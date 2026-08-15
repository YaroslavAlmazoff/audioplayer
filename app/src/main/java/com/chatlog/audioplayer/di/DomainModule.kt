package com.chatlog.audioplayer.di

import com.chatlog.domain.AudioPlayer
import com.chatlog.domain.AudioRepository
import com.chatlog.domain.logger.Logger
import com.chatlog.domain.usecases.Init
import com.chatlog.domain.usecases.ToggleFavourite
import com.chatlog.domain.usecases.ToggleAudioPlayback
import com.chatlog.audioplayer.logger.AndroidLogger
import com.chatlog.domain.util.ExtractArtist
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import com.chatlog.domain.util.IsFileAvailableByUri

@Module
@InstallIn(ViewModelComponent::class)
class DomainModule {
    @Provides
    fun provideLogger(): Logger = AndroidLogger()

    @Provides
    fun provideInit(audioRepository: AudioRepository, extractArtist: ExtractArtist, logger: Logger): Init {
        return Init(audioRepository, extractArtist, logger)
    }

    @Provides
    fun provideToggleAudioPlayback(audioPlayer: AudioPlayer, isFileAvailableByUri: IsFileAvailableByUri, logger: Logger): ToggleAudioPlayback {
        return ToggleAudioPlayback(audioPlayer, isFileAvailableByUri, logger)
    }

    @Provides
    fun provideToggleFavourite(audioRepository: AudioRepository): ToggleFavourite {
        return ToggleFavourite(audioRepository)
    }

    @Provides
    fun provideExtractArtist(): ExtractArtist {
        return ExtractArtist()
    }
}