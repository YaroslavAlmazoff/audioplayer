package com.chatlog.infrastructure.storage

import android.content.Context
import android.database.ContentObserver
import android.media.MediaMetadataRetriever
import android.net.Uri
import com.chatlog.infrastructure.models.AudioAlbumInfrastructure
import com.chatlog.infrastructure.models.AudioInfrastructure
import android.provider.MediaStore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.io.File

class MediaStore(private val context: Context, private val isFileAvailableByUri: com.chatlog.domain.util.IsFileAvailableByUri): ExternalStorage {
    companion object {
        const val MIN_DURATION = 10000
    }

    override fun getAudios(): Flow<List<AudioInfrastructure>> = callbackFlow {
        val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

        val observer = object : ContentObserver(null) {
            override fun onChange(selfChange: Boolean) {
                trySend(fetchAudio())
            }
        }
        context.contentResolver.registerContentObserver(uri, true, observer)
        trySend(fetchAudio())
        awaitClose {
            context.contentResolver.unregisterContentObserver(observer)
        }
    }

    override suspend fun getAudiosOnce(): List<AudioInfrastructure> {
        return fetchAudio()
    }

    private fun fetchAudio(): List<AudioInfrastructure> {
        val audioUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val audioList = mutableListOf<AudioInfrastructure>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.ALBUM
        )
        val selection = "${MediaStore.Audio.Media.DURATION} > ?"
        val selectionArgs = arrayOf("$MIN_DURATION")
        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"

        val cursor = context.contentResolver.query(
            audioUri,
            projection,
            selection,
            selectionArgs,
            sortOrder,
        )

        cursor?.use { it ->
            val idColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val durationColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val albumColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)

            while (it.moveToNext()) {
                val id = it.getLong(idColumn)
                val title = it.getString(titleColumn)
                val artist = it.getString(artistColumn)
                val duration = it.getLong(durationColumn)
                val albumTitle = it.getString(albumColumn)
                val trackUri = Uri.withAppendedPath(audioUri, id.toString())
                val albumImageUri = getEmbeddedAlbumArt(trackUri)
                val isAlbumImageAvailable = isFileAvailableByUri(albumImageUri.toString())

                audioList.add(
                    AudioInfrastructure(
                        id = id,
                        title = title,
                        duration = duration,
                        isInFavourites = false,
                        artist = artist,
                        uri = trackUri, // изменил на trackUri
                        albumId = null,
                        album = AudioAlbumInfrastructure(
                            id = null,
                            title = albumTitle,
                            imageUri = if (isAlbumImageAvailable) albumImageUri else null
                        )
                    )
                )
            }
        }

        return audioList
    }

    private fun getEmbeddedAlbumArt(uri: Uri): Uri? {
        return try {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(context, uri)
            val artBytes = retriever.embeddedPicture
            retriever.release()
            if(artBytes != null) {
                val file = File(context.cacheDir, "art_${System.currentTimeMillis()}.jpg")
                file.writeBytes(artBytes)
                Uri.fromFile(file)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }













}