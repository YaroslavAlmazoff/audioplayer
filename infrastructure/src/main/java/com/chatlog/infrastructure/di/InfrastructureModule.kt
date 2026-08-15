package com.chatlog.infrastructure.di

import android.content.Context
import com.chatlog.domain.AudioPlayer
import com.chatlog.domain.AudioRepository
import com.chatlog.infrastructure.AudioPlayerImpl
import com.chatlog.infrastructure.AudioRepositoryImpl
import com.chatlog.infrastructure.storage.DB
import com.chatlog.infrastructure.storage.MediaStore
import com.chatlog.infrastructure.storage.ExternalStorage
import com.chatlog.infrastructure.storage.RoomStorage
import com.chatlog.infrastructure.storage.room.MyDatabase
import com.chatlog.infrastructure.storage.room.AudioDao
import androidx.media3.exoplayer.ExoPlayer
import com.chatlog.infrastructure.player.ExoPlayerImpl
import com.chatlog.infrastructure.player.IPlayer
import com.chatlog.infrastructure.util.IsFileAvailableByUri
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Singleton
import dagger.hilt.components.SingletonComponent


@Module
@InstallIn(SingletonComponent::class)
class InfrastructureModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext appContext: Context): MyDatabase {
        return MyDatabase.getDatabase(appContext)
    }

    @Provides
    @Singleton
    fun provideAudioDao(database: MyDatabase): AudioDao {
        return database.audioDao
    }

    @Provides @Singleton
    fun provideExternalStorage(@ApplicationContext context: Context, isFileAvailableByUri: com.chatlog.domain.util.IsFileAvailableByUri): ExternalStorage {
        return MediaStore(context, isFileAvailableByUri)
    }

    @Provides @Singleton
    fun provideDBStorage(audioDao: AudioDao): DB {
        return RoomStorage(audioDao)
    }

    @Provides @Singleton
    fun provideExoPlayer(exoPlayer: ExoPlayer): IPlayer {
        return ExoPlayerImpl(exoPlayer)
    }

    @Provides @Singleton
    fun provideAudioRepository(storage: ExternalStorage, db: DB): AudioRepository {
        return AudioRepositoryImpl(storage, db)
    }

    @Provides @Singleton
    fun provideAudioPlayer(player: IPlayer): AudioPlayer {
        return AudioPlayerImpl(player)
    }

    @Provides @Singleton
    fun provideExoPlayerLibrary(@ApplicationContext context: Context): ExoPlayer {
        return ExoPlayer.Builder(context).build()
    }

    @Provides @Singleton
    fun provideIsFileAvailableByUri(@ApplicationContext context: Context): com.chatlog.domain.util.IsFileAvailableByUri {
        return IsFileAvailableByUri(context)
    }
}