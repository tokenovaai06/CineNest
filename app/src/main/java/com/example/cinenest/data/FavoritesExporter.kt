package com.example.cinenest.data

import com.example.cinenest.model.Movie

fun favoritesToText(movies: List<Movie>): String {
    return movies.joinToString(separator = "\n") { movie ->
        "${movie.title} | ${movie.year} | ${movie.rating} | ${movie.genre}"
    }
}