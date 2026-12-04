package com.example.cinenest

import com.example.cinenest.data.favoritesToText
import com.example.cinenest.model.Movie
import org.junit.Assert.assertEquals
import org.junit.Test

class FavoritesExporterTest {

    @Test
    fun formatsMovieCorrectly() {
        val movie = Movie(
            id = 1,
            title = "Interstellar",
            description = "Space adventure",
            rating = 8.7,
            year = 2014,
            genre = "Sci-Fi",
            isFavorite = true
        )

        val result = favoritesToText(listOf(movie))

        assertEquals(
            "Interstellar | 2014 | 8.7 | Sci-Fi",
            result
        )
    }

    @Test
    fun emptyListReturnsEmptyText() {
        val result = favoritesToText(emptyList())

        assertEquals("", result)
    }
}