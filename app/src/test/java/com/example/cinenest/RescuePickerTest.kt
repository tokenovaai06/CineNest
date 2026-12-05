package com.example.cinenest

import com.example.cinenest.data.genreIdsFor
import com.example.cinenest.data.rescueGenres
import com.example.cinenest.model.Movie
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RescuePickerTest {

    private fun movie(genre: String) = Movie(
        id = 1,
        title = "Movie",
        description = "",
        rating = 7.0,
        year = 2020,
        genre = genre
    )

    @Test
    fun commonGenres_arePreferred() {
        val genres = rescueGenres(listOf(movie("Action, Comedy")), listOf(movie("Comedy, Drama")))

        assertEquals(setOf("Comedy"), genres)
    }

    @Test
    fun withoutCommonGenres_allLikedGenresAreUsed() {
        val genres = rescueGenres(listOf(movie("Action")), listOf(movie("Drama")))

        assertEquals(setOf("Action", "Drama"), genres)
    }

    @Test
    fun nothingLiked_givesNoGenres() {
        assertTrue(rescueGenres(emptyList(), emptyList()).isEmpty())
    }

    @Test
    fun genreNames_areTurnedBackIntoIds() {
        assertEquals(listOf(28, 35), genreIdsFor(setOf("Comedy", "Action", "Unknown")))
    }
}
