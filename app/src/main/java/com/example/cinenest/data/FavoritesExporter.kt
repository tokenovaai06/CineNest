package com.example.cinenest.data

import android.content.Context
import com.example.cinenest.model.Movie
import java.io.File

fun favoritesToText(movies: List<Movie>): String {
    return movies.joinToString(separator = "\n") { movie ->
        "${movie.title} | ${movie.year} | ${movie.rating} | ${movie.genre}"
    }
}

fun exportFavorites(context: Context, movies: List<Movie>): File {
    val file = File(context.filesDir, "favorites.txt")
    file.writeText(favoritesToText(movies))
    return file
}