package com.example.movie_app_filmbeat_charif.network

import com.example.movie_app_filmbeat_charif.models.TmdbResponse
import com.example.movie_app_filmbeat_charif.models.TvDetailResponse
import com.example.movie_app_filmbeat_charif.models.SeasonResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApi {
    @GET("search/multi")
    suspend fun searchMulti(
        @Query("query") query: String,
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "fr-FR"
    ): Response<TmdbResponse>

    @GET("tv/{tv_id}")
    suspend fun getTvDetails(
        @Path("tv_id") tvId: Int,
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "fr-FR"
    ): Response<TvDetailResponse>

    @GET("tv/{tv_id}/season/{season_number}")
    suspend fun getSeasonDetails(
        @Path("tv_id") tvId: Int,
        @Path("season_number") seasonNumber: Int,
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "fr-FR"
    ): Response<SeasonResponse>
}
