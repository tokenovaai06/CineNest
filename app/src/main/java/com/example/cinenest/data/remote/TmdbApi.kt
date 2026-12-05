package com.example.cinenest.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApi {

    @GET("movie/popular")
    suspend fun getPopularMovies(@Query("page") page: Int): MovieListResponse

    // Movies of the given genres; "28|35" means Action or Comedy
    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("with_genres") genres: String,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("vote_count.gte") minVotes: Int = 200
    ): MovieListResponse

    @GET("movie/top_rated")
    suspend fun getTopRatedMovies(): MovieListResponse

    @GET("movie/{id}/videos")
    suspend fun getVideos(@Path("id") movieId: Int): VideoListResponse
}
