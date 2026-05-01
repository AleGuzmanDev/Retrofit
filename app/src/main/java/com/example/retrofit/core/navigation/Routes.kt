package com.example.retrofit.core.navigation

object Routes {
    const val MOVIE_LIST = "movie_list"
    const val MOVIE_DETAIL = "movie_detail/{movieId}"

    fun movieDetail(movieId: Int) = "movie_detail/$movieId"
}
