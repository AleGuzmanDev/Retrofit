package com.example.retrofit.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.retrofit.data.local.dao.GenreDao
import com.example.retrofit.data.local.dao.MovieDao
import com.example.retrofit.data.local.dao.MovieDetailDao
import com.example.retrofit.data.local.entity.GenreEntity
import com.example.retrofit.data.local.entity.MovieEntity
import com.example.retrofit.data.local.entity.MovieDetailEntity

@Database(
    entities = [MovieEntity::class, GenreEntity::class, MovieDetailEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao
    abstract fun genreDao(): GenreDao
    abstract fun movieDetailDao(): MovieDetailDao
}
