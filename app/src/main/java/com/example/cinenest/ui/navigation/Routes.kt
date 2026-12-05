package com.example.cinenest.ui.navigation

object Routes {
    const val MOVIE_LIST = "movie_list"
    const val MOVIE_DETAILS = "movie_details/{movieId}"
    const val MATCH = "match"
    const val FAVORITES = "favorites"
    const val NOTES = "notes"
    const val SHAKE = "shake"

    fun movieDetails(movieId: Int): String = "movie_details/$movieId"
}