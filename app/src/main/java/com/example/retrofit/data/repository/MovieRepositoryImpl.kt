package com.example.retrofit.data.repository

import com.example.retrofit.core.utils.NetworkMonitor
import com.example.retrofit.data.local.dao.GenreDao
import com.example.retrofit.data.local.dao.MovieDao
import com.example.retrofit.data.local.dao.MovieDetailDao
import com.example.retrofit.data.remote.TmdbApiService
import com.example.retrofit.domain.repository.MovieRepository
import com.example.retrofit.data.mapper.toDomain
import com.example.retrofit.data.mapper.toEntity
import com.example.retrofit.domain.model.Genre
import com.example.retrofit.domain.model.Movie
import com.example.retrofit.domain.model.MovieDetail
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MovieRepositoryImpl @Inject constructor(
    private val api: TmdbApiService,
    private val movieDao: MovieDao,
    private val genreDao: GenreDao,
    private val movieDetailDao: MovieDetailDao,
    private val networkMonitor: NetworkMonitor
) : MovieRepository {

    override suspend fun getPopularMovies(page: Int): Result<List<Movie>> =
        runCatching {
            if (networkMonitor.isCurrentlyConnected()) {
                val response = api.getPopularMovies(page)
                val movies = response.results
                if (page == 1) movieDao.clearAll()
                movieDao.insertMovies(movies.map { it.toEntity() })
                movies.map { it.toDomain() }
            } else {
                movieDao.getAllMoviesOnce().map { it.toDomain() }
            }
        }

    override suspend fun searchMovies(query: String, page: Int): Result<List<Movie>> =
        runCatching {
            val response = api.searchMovies(query = query, page = page)
            response.results.map { it.toDomain() }
        }

    override suspend fun discoverByGenre(genreId: Int, page: Int): Result<List<Movie>> =
        runCatching {
            val response = api.discoverByGenre(genreId = genreId, page = page)
            response.results.map { it.toDomain() }
        }

    override suspend fun getMovieDetail(movieId: Int): Result<MovieDetail> =
        runCatching {
            if (networkMonitor.isCurrentlyConnected()) {
                runCatching {
                    val dto = api.getMovieDetail(movieId)
                    movieDetailDao.insert(dto.toEntity())
                    dto.toDomain()
                }.getOrElse { networkError ->
                    movieDetailDao.getById(movieId)?.toDomain() ?: throw networkError
                }
            } else {
                movieDetailDao.getById(movieId)?.toDomain()
                    ?: error("No internet connection and no cached details for this movie")
            }
        }

    override suspend fun getGenres(): Result<List<Genre>> =
        runCatching {
            if (networkMonitor.isCurrentlyConnected()) {
                val response = api.getGenreList()
                genreDao.insertGenres(response.genres.map { it.toEntity() })
                response.genres.map { it.toDomain() }
            } else {
                genreDao.getAllGenresOnce().map { it.toDomain() }
            }
        }

    override fun getCachedMovies(): Flow<List<Movie>> =
        movieDao.getAllMovies().map { list -> list.map { it.toDomain() } }

    override fun getCachedGenres(): Flow<List<Genre>> =
        genreDao.getAllGenres().map { list -> list.map { it.toDomain() } }

    override suspend fun clearMovieCache() = movieDao.clearAll()
}
