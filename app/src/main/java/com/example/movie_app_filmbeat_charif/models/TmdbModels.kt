package com.example.movie_app_filmbeat_charif.models

import com.google.gson.annotations.SerializedName
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

data class TmdbResponse(
    val results: List<TmdbResult>
)

data class TmdbResult(
    val id: Int,
    @SerializedName("media_type") val mediaType: String?, // "movie" or "tv"
    @SerializedName("title") val movieTitle: String?,
    @SerializedName("name") val tvShowName: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("first_air_date") val firstAirDate: String?,
    @SerializedName("vote_average") val voteAverage: Double,
    @SerializedName("overview") val overview: String?
) : Serializable {
    val title: String get() = movieTitle ?: tvShowName ?: "Inconnu"
    val date: String get() = releaseDate ?: firstAirDate ?: ""
    val year: String get() = if (date.length >= 4) date.substring(0, 4) else ""
    val rating: Float get() = (voteAverage / 2).toFloat()
    
    fun toMovie() = Movie(
        id = id,
        title = title,
        description = overview ?: "",
        genre = if (mediaType == "movie") "Film" else "Série TV",
        year = year,
        duration = "--",
        director = "TMDB",
        rating = voteAverage,
        posterUrl = "https://image.tmdb.org/t/p/w500$posterPath",
        bannerUrl = "https://image.tmdb.org/t/p/original$backdropPath",
        popularity = "N/A",
        views = "N/A",
        userScore = (voteAverage * 10).toInt(),
        likesPercentage = (voteAverage * 10).toInt()
    )
}

data class TvDetailResponse(
    val id: Int,
    val name: String,
    val overview: String,
    val seasons: List<SeasonInfo>
)

data class SeasonInfo(
    val id: Int,
    val name: String,
    @SerializedName("season_number") val seasonNumber: Int,
    @SerializedName("episode_count") val episodeCount: Int,
    @SerializedName("poster_path") val posterPath: String?
)

data class SeasonResponse(
    val id: Int,
    val episodes: List<EpisodeInfo>
)

data class EpisodeInfo(
    val id: Int,
    val name: String,
    @SerializedName("episode_number") val episodeNumber: Int,
    @SerializedName("season_number") val seasonNumber: Int,
    @SerializedName("vote_average") val voteAverage: Double,
    @SerializedName("still_path") val stillPath: String?
) {
    val code: String get() = "S%02dE%02d".format(seasonNumber, episodeNumber)
    val rating: Float get() = (voteAverage / 2).toFloat()
}

@Entity(tableName = "search_history")
data class SearchHistory(
    @PrimaryKey val query: String,
    val timestamp: Long = System.currentTimeMillis()
)
