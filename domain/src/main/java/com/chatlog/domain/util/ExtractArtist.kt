package com.chatlog.domain.util

class ExtractArtist {
    operator fun invoke(title: String): Pair<String, String?> {
        val delimiter =
            if(title.contains(" - ")) " - "
            else if(title.contains("-")) "-"
            else null
        val artist = if(delimiter != null) title.split(delimiter)[0] else null
        val titleWithoutArtist = title.replace("$artist$delimiter", "")
        return Pair(titleWithoutArtist, artist)
    }
}