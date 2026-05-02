package com.example.retrofit.di

import android.content.Context
import androidx.room.Room
import com.example.retrofit.data.local.AppDatabase
import com.example.retrofit.data.local.dao.GenreDao
import com.example.retrofit.data.local.dao.MovieDao
import com.example.retrofit.data.local.dao.MovieDetailDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "movieapp.db"
        )
            .build()

    @Provides
    fun provideMovieDao(db: AppDatabase): MovieDao = db.movieDao()

    @Provides
    fun provideGenreDao(db: AppDatabase): GenreDao = db.genreDao()

    @Provides
    fun provideMovieDetailDao(db: AppDatabase): MovieDetailDao = db.movieDetailDao()
}
