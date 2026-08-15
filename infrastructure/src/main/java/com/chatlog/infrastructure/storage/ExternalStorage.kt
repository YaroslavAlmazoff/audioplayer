package com.chatlog.infrastructure.storage

import com.chatlog.infrastructure.models.AudioInfrastructure
import kotlinx.coroutines.flow.Flow

interface ExternalStorage {
    fun getAudios(): Flow<List<AudioInfrastructure>>
    suspend fun getAudiosOnce(): List<AudioInfrastructure>
}