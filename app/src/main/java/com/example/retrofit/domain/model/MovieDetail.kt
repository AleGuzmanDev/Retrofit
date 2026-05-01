package com.example.retrofit.domain.model

data class MovieDetail(
    val id: Int,
    val title: String,
    val originalTitle: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val voteAverage: Double,
    val voteCount: Int,
    val releaseDate: String,
    val runtime: Int?,
    val genres: List<Genre>,
    val tagline: String?,
    val status: String,
    val budget: Long,
    val revenue: Long,
    val originalLanguage: String
)