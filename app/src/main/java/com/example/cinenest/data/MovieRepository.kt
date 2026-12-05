package com.example.cinenest.data

import com.example.cinenest.data.local.MovieDao
import com.example.cinenest.data.local.MovieEntity
import com.example.cinenest.data.remote.TmdbApi
import com.example.cinenest.model.Movie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// TMDB always returns 20 movies per page
private const val PAGE_SIZE = 20

// Puts movies found by the rescue round after the popular pages
private const val RESCUE_POSITION = 100_000

class MovieRepository(
    private val api: TmdbApi,
    private val movieDao: MovieDao
) {

    val movies: Flow<List<Movie>> = movieDao.observeAll().map { entities ->
        entities.map { it.toMovie() }
    }

    // Loads page 1 again and removes old pages. Returns true if TMDB has more pages.
    suspend fun refreshPopularMovies(): Boolean = loadPage(page = 1, replaceOld = true)

    // Adds the next page to the end of the list. Returns true if TMDB has more pages.
    suspend fun loadPopularPage(page: Int): Boolean = loadPage(page = page, replaceOld = false)

    private suspend fun loadPage(page: Int, replaceOld: Boolean): Boolean {
        val response = api.getPopularMovies(page = page)
        val saved = movieDao.getAll().associateBy { it.id }
        val entities = response.results.mapIndexed { index, dto ->
            val old = saved[dto.id]
            dto.toEntity(
                position = (page - 1) * PAGE_SIZE + index,
                isFavorite = old?.isFavorite ?: false,
                isWatched = old?.isWatched ?: false
            )
        }
        if (replaceOld) {
            movieDao.deleteUnusedTmdbMovies(keepIds = entities.map { it.id })
        }
        movieDao.upsertAll(entities)
        return response.page < response.totalPages
    }

    // Up to 5 new movies of the given genres. Movies already swiped or watched are left out.
    suspend fun findRescueMovies(genres: Set<String>, excludeIds: Set<Int>): List<Movie> {
        val genreIds = genreIdsFor(genres)
        val response = if (genreIds.isEmpty()) {
            api.getTopRatedMovies()
        } else {
            api.discoverMovies(genres = genreIds.joinToString("|"))
        }
        val saved = movieDao.getAll().associateBy { it.id }
        val entities = response.results
            .filter { it.id !in excludeIds && saved[it.id]?.isWatched != true }
            .shuffled()
            .take(RESCUE_DECK_SIZE)
            .mapIndexed { index, dto ->
                saved[dto.id] ?: dto.toEntity(
                    position = RESCUE_POSITION + index,
                    isFavorite = false,
                    isWatched = false
                )
            }
        // Saved in Room, so the details screen can open them
        movieDao.insertIfMissing(entities)
        return entities.map { it.toMovie() }
    }

    // Null means TMDB has no YouTube trailer for this movie
    suspend fun getTrailerUrl(movieId: Int): String? =
        pickTrailerUrl(api.getVideos(movieId).results)

    suspend fun toggleFavorite(movieId: Int) {
        movieDao.toggleFavorite(movieId)
    }

    suspend fun toggleWatched(movieId: Int) {
        movieDao.toggleWatched(movieId)
    }

    // Delete: removes a movie from the database. The list updates by itself through the Flow.
    suspend fun deleteMovie(movieId: Int) {
        movieDao.deleteById(movieId)
    }
}
