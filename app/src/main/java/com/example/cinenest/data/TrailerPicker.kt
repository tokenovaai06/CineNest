package com.example.cinenest.data

import com.example.cinenest.data.remote.VideoDto

private const val YOUTUBE_WATCH_URL = "https://www.youtube.com/watch?v="

// Only YouTube trailers count. An official one wins over a fan upload.
fun pickTrailerUrl(videos: List<VideoDto>): String? {
    val trailers = videos.filter { it.site == "YouTube" && it.type == "Trailer" }
    val best = trailers.firstOrNull { it.official } ?: trailers.firstOrNull()
    return best?.let { YOUTUBE_WATCH_URL + it.key }
}
