package com.example.cinenest

import com.example.cinenest.data.pickTrailerUrl
import com.example.cinenest.data.remote.VideoDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TrailerPickerTest {

    @Test
    fun officialTrailer_winsOverUnofficial() {
        val videos = listOf(
            VideoDto(key = "fan", site = "YouTube", type = "Trailer"),
            VideoDto(key = "real", site = "YouTube", type = "Trailer", official = true)
        )

        assertEquals("https://www.youtube.com/watch?v=real", pickTrailerUrl(videos))
    }

    @Test
    fun otherSitesAndTypes_areIgnored() {
        val videos = listOf(
            VideoDto(key = "a", site = "Vimeo", type = "Trailer"),
            VideoDto(key = "b", site = "YouTube", type = "Teaser")
        )

        assertNull(pickTrailerUrl(videos))
    }
}
