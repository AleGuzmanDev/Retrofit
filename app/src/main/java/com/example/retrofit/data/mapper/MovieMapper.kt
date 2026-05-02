package com.example.retrofit.data.mapper

import com.example.retrofit.data.local.entity.GenreEntity
import com.example.retrofit.data.local.entity.MovieDetailEntity
import com.example.retrofit.data.local.entity.MovieEntity
import com.example.retrofit.data.remote.dto.GenreDto
import com.example.retrofit.data.remote.dto.MovieDetailDto
import com.example.retrofit.data.remote.dto.MovieDto
import com.example.retrofit.domain.model.Genre
import com.example.retrofit.domain.model.Movie
import com.example.retrofit.domain.model.MovieDetail

fun MovieDto.toDomain() = Movie(
    id = id,
    title = title,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    voteAverage = voteAverage,
    releaseDate = releaseDate.orEmpty(),
    genreIds = genreIds
)

fun MovieDto.toEntity() = MovieEntity(
    id = id,
    title = title,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    voteAverage = voteAverage,
    releaseDate = releaseDate.orEmpty(),
    genreIds = genreIds.joinToString(",")
)

fun MovieEntity.toDomain() = Movie(
    id = id,
    title = title,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    voteAverage = voteAverage,
    releaseDate = releaseDate,
    genreIds = if (genreIds.isBlank()) emptyList()
    else genreIds.split(",").mapNotNull { it.trim().toIntOrNull() }
)

fun GenreDto.toDomain() = Genre(id = id, name = name)

fun GenreDto.toEntity() = GenreEntity(id = id, name = name)

fun GenreEntity.toDomain() = Genre(id = id, name = name)

fun MovieDetailDto.toDomain() = MovieDetail(
    id = id,
    title = title,
    originalTitle = originalTitle,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    voteAverage = voteAverage,
    voteCount = voteCount,
    releaseDate = releaseDate.orEmpty(),
    runtime = runtime,
    genres = genres.map { it.toDomain() },
    tagline = tagline,
    status = status,
    budget = budget,
    revenue = revenue,
    originalLanguage = originalLanguage
)

private const val GENRE_PAIR_SEP = ","
private const val GENRE_FIELD_SEP = "|"

private fun List<Genre>.encode(): String =
    joinToString(GENRE_PAIR_SEP) { "${it.id}$GENRE_FIELD_SEP${it.name}" }

private fun String.decodeGenres(): List<Genre> {
    if (isBlank()) return emptyList()
    return split(GENRE_PAIR_SEP).mapNotNull { pair ->
        val parts = pair.split(GENRE_FIELD_SEP)
        val id = parts.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
        val name = parts.getOrNull(1).orEmpty()
        Genre(id = id, name = name)
    }
}

fun MovieDetailDto.toEntity() = MovieDetailEntity(
    id = id,
    title = title,
    originalTitle = originalTitle,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    voteAverage = voteAverage,
    voteCount = voteCount,
    releaseDate = releaseDate.orEmpty(),
    runtime = runtime,
    genres = genres.map { Genre(it.id, it.name) }.encode(),
    tagline = tagline,
    status = status,
    budget = budget,
    revenue = revenue,
    originalLanguage = originalLanguage
)

fun MovieDetailEntity.toDomain() = MovieDetail(
    id = id,
    title = title,
    originalTitle = originalTitle,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    voteAverage = voteAverage,
    voteCount = voteCount,
    releaseDate = releaseDate,
    runtime = runtime,
    genres = genres.decodeGenres(),
    tagline = tagline,
    status = status,
    budget = budget,
    revenue = revenue,
    originalLanguage = originalLanguage
)
