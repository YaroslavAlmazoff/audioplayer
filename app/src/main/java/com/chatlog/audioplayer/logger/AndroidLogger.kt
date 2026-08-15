package com.chatlog.audioplayer.logger

import android.util.Log
import com.chatlog.domain.logger.Logger

class AndroidLogger : Logger {
    override fun log(message: String) {
        Log.e("TAG", message)
    }
}