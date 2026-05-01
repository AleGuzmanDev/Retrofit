package com.example.retrofit.data.remote.dto

import com.google.gson.annotations.SerializedName

data class GenreListResponseDto(
    @SerializedName("genres") val genres: List<GenreDto>
)
