package com.chatlog.domain.util

interface IsFileAvailableByUri {
    operator fun invoke(uri: String?): Boolean
}