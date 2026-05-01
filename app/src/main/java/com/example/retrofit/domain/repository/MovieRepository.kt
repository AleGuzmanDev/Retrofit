package com.example.retrofit.domain.repository

import com.example.retrofit.domain.model.Genre
import com.example.retrofit.domain.model.Movie
import com.example.retrofit.domain.model.MovieDetail
import kotlinx.coroutines.flow.Flow

interface MovieRepository {

    // Endpoint 1: GET /search/movie
    suspend fun searchMovies(query: String, page: Int): Result<List<Movie>>

    // Endpoint 2: GET /discover/movie (filter by genre)
    suspend fun discoverByGenre(genreId: Int, page: Int): Result<List<Movie>>

    // Endpoint 3: GET /movie/{id}
    suspend fun getMovieDetail(movieId: Int): Result<MovieDetail>

    // Endpoint 4: GET /genre/movie/list
    suspend fun getGenres(): Result<List<Genre>>

    // Endpoint 5: GET /movie/popular
    suspend fun getPopularMovies(page: Int): Result<List<Movie>>

    fun getCachedMovies(): Flow<List<Movie>>
    fun getCachedGenres(): Flow<List<Genre>>
    suspend fun clearMovieCache()
}
