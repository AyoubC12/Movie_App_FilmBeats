package com.example.movie_app_filmbeat_charif.network

import com.example.movie_app_filmbeat_charif.BuildConfig
import com.example.movie_app_filmbeat_charif.models.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import retrofit2.Response

class MainRepository(private val api: TmdbApi, private val dao: SearchHistoryDao) {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    suspend fun searchMulti(query: String): Response<TmdbResponse> {
        return api.searchMulti(query, BuildConfig.TMDB_API_KEY)
    }

    suspend fun getTvDetails(tvId: Int) = api.getTvDetails(tvId, BuildConfig.TMDB_API_KEY)

    suspend fun getSeasonDetails(tvId: Int, seasonNumber: Int) = 
        api.getSeasonDetails(tvId, seasonNumber, BuildConfig.TMDB_API_KEY)

    suspend fun getRecentSearches() = dao.getRecentSearches()

    suspend fun insertSearch(query: String) {
        if (query.isNotBlank()) {
            dao.insertSearch(SearchHistory(query.trim()))
        }
    }

    suspend fun clearHistory() = dao.clearHistory()

    // Firestore Rating Operations
    suspend fun saveRating(mediaId: Int, mediaType: String, rating: Float, episodeId: Int? = null) {
        val userId = auth.currentUser?.uid ?: return
        val docId = if (episodeId != null) "ep_${episodeId}" else "${mediaType}_${mediaId}"
        
        val ratingData = hashMapOf(
            "userId" to userId,
            "mediaId" to mediaId,
            "mediaType" to mediaType,
            "rating" to rating,
            "episodeId" to episodeId,
            "timestamp" to System.currentTimeMillis()
        )

        firestore.collection("users").document(userId)
            .collection("ratings").document(docId)
            .set(ratingData).await()
    }

    suspend fun getUserRating(mediaId: Int, mediaType: String, episodeId: Int? = null): Float? {
        val userId = auth.currentUser?.uid ?: return null
        val docId = if (episodeId != null) "ep_${episodeId}" else "${mediaType}_${mediaId}"
        
        return try {
            val doc = firestore.collection("users").document(userId)
                .collection("ratings").document(docId)
                .get().await()
            doc.getDouble("rating")?.toFloat()
        } catch (e: Exception) {
            null
        }
    }
}
