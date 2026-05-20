package com.example.movie_app_filmbeat_charif

import androidx.lifecycle.*
import com.example.movie_app_filmbeat_charif.models.*
import com.example.movie_app_filmbeat_charif.network.MainRepository
import kotlinx.coroutines.launch

class DetailViewModel(private val repository: MainRepository) : ViewModel() {

    private val _tvDetails = MutableLiveData<TvDetailResponse>()
    val tvDetails: LiveData<TvDetailResponse> = _tvDetails

    private val _seasonDetails = MutableLiveData<Pair<Int, List<EpisodeInfo>>>()
    val seasonDetails: LiveData<Pair<Int, List<EpisodeInfo>>> = _seasonDetails

    private val _userMediaRating = MutableLiveData<Float?>()
    val userMediaRating: LiveData<Float?> = _userMediaRating

    private val _episodeRatings = MutableLiveData<Map<Int, Float>>() // episodeId to rating
    val episodeRatings: LiveData<Map<Int, Float>> = _episodeRatings

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadTvDetails(tvId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.getTvDetails(tvId)
                if (response.isSuccessful) {
                    _tvDetails.value = response.body()
                }
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadSeasonDetails(tvId: Int, seasonNumber: Int) {
        viewModelScope.launch {
            try {
                val response = repository.getSeasonDetails(tvId, seasonNumber)
                if (response.isSuccessful) {
                    val episodes = response.body()?.episodes ?: emptyList()
                    _seasonDetails.value = Pair(seasonNumber, episodes)
                    
                    // Load ratings for these episodes
                    episodes.forEach { ep ->
                        loadEpisodeRating(tvId, ep.id)
                    }
                }
            } catch (e: Exception) { }
        }
    }

    fun loadMediaRating(mediaId: Int, mediaType: String) {
        viewModelScope.launch {
            val rating = repository.getUserRating(mediaId, mediaType)
            _userMediaRating.value = rating
        }
    }

    private fun loadEpisodeRating(tvId: Int, episodeId: Int) {
        viewModelScope.launch {
            val rating = repository.getUserRating(tvId, "tv", episodeId)
            rating?.let {
                val current = _episodeRatings.value?.toMutableMap() ?: mutableMapOf()
                current[episodeId] = it
                _episodeRatings.value = current
            }
        }
    }

    fun saveMediaRating(mediaId: Int, mediaType: String, rating: Float) {
        viewModelScope.launch {
            repository.saveRating(mediaId, mediaType, rating)
            _userMediaRating.value = rating
        }
    }

    fun saveEpisodeRating(tvId: Int, episodeId: Int, rating: Float) {
        viewModelScope.launch {
            repository.saveRating(tvId, "tv", rating, episodeId)
            val current = _episodeRatings.value?.toMutableMap() ?: mutableMapOf()
            current[episodeId] = rating
            _episodeRatings.value = current
        }
    }
}

class DetailViewModelFactory(private val repository: MainRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DetailViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
