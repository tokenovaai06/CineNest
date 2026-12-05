package com.example.cinenest.data

import com.example.cinenest.model.Movie

const val RESCUE_DECK_SIZE = 5

private fun genresOf(movies: List<Movie>): Set<String> =
    movies.flatMap { it.genre.split(", ") }.toSet()

// Genres that both players liked. If there are none, genres that anyone liked.
fun rescueGenres(playerOneLikes: List<Movie>, playerTwoLikes: List<Movie>): Set<String> {
    val first = genresOf(playerOneLikes)
    val second = genresOf(playerTwoLikes)
    val common = first intersect second
    return common.ifEmpty { first union second }
}
