package com.example.retrofit.data.remote

import com.example.retrofit.data.remote.dto.GenreListResponseDto
import com.example.retrofit.data.remote.dto.MovieDetailDto
import com.example.retrofit.data.remote.dto.MovieListResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApiService {

    // Endpoint 1: Search movies by title
    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): MovieListResponseDto

    // Endpoint 2: Discover movies filtered by genre
    @GET("discover/movie")
    suspend fun discoverByGenre(
        @Query("with_genres") genreId: Int,
        @Query("page") page: Int = 1,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("language") language: String = "en-US"
    ): MovieListResponseDto

    // Endpoint 3: Movie detail (full info)
    @GET("movie/{movie_id}")
    suspend fun getMovieDetail(
        @Path("movie_id") movieId: Int,
        @Query("language") language: String = "en-US"
    ): MovieDetailDto

    // Endpoint 4: Genre list (for filter dropdown)
    @GET("genre/movie/list")
    suspend fun getGenreList(
        @Query("language") language: String = "en-US"
    ): GenreListResponseDto

    // Endpoint 5: Popular movies (used for home feed + pagination)
    @GET("movie/popular")
    suspend fun getPopularMovies(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): MovieListResponseDto
}
