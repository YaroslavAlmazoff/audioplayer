package com.chatlog.infrastructure.storage.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.chatlog.infrastructure.storage.room.entities.AudioAlbumEntity
import com.chatlog.infrastructure.storage.room.entities.AudioEntity

@Database(entities = [AudioEntity::class, AudioAlbumEntity::class], version = 1)
abstract class MyDatabase : RoomDatabase() {

    abstract val audioDao: AudioDao

    companion object {
        @Volatile
        private var INSTANCE: MyDatabase? = null

        fun getDatabase(context: Context): MyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MyDatabase::class.java,
                    "audio_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}