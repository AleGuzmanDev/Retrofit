package com.example.retrofit.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.retrofit.data.local.entity.MovieDetailEntity

@Dao
interface MovieDetailDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(detail: MovieDetailEntity)

    @Query("SELECT * FROM movie_details WHERE id = :movieId LIMIT 1")
    suspend fun getById(movieId: Int): MovieDetailEntity?
}
