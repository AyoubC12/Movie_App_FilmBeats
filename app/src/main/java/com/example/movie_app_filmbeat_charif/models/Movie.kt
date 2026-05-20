package com.example.movie_app_filmbeat_charif.models

import java.io.Serializable

data class Movie(
    val id: Int,
    val title: String,
    val description: String,
    val genre: String,
    val year: String,
    val duration: String,
    val director: String,
    val rating: Double,
    val posterUrl: String,
    val bannerUrl: String,
    val popularity: String,
    val views: String,
    val userScore: Int,
    val likesPercentage: Int
) : Serializable