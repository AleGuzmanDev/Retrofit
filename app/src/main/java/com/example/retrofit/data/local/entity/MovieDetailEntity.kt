package com.example.retrofit.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movie_details")
data class MovieDetailEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val originalTitle: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val voteAverage: Double,
    val voteCount: Int,
    val releaseDate: String,
    val runtime: Int?,
    // Stored as "id:name,id:name" pairs (e.g., "28:Action,12:Adventure")
    val genres: String,
    val tagline: String?,
    val status: String,
    val budget: Long,
    val revenue: Long,
    val originalLanguage: String
)
