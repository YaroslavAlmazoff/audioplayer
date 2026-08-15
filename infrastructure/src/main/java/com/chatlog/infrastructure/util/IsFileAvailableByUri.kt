package com.chatlog.infrastructure.util

import android.content.Context
import android.net.Uri
import com.chatlog.domain.util.IsFileAvailableByUri
import java.io.FileNotFoundException
import javax.inject.Inject
import androidx.core.net.toUri

class IsFileAvailableByUri(private val context: Context): IsFileAvailableByUri { // переписать
    override operator fun invoke(uri: String?): Boolean {
        if (uri.isNullOrEmpty()) return false
        return try {
            context.contentResolver.openInputStream(uri.toUri())?.close()
            true
        } catch (e: FileNotFoundException) {
            false
        } catch (e: SecurityException) {
            false
        }
    }
}