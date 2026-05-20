package com.example.movie_app_filmbeat_charif

import androidx.lifecycle.*
import com.example.movie_app_filmbeat_charif.models.TmdbResult
import com.example.movie_app_filmbeat_charif.network.MainRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainViewModel(private val repository: MainRepository) : ViewModel() {

    private val _allResults = MutableLiveData<List<TmdbResult>>()
    private val _currentFilter = MutableLiveData<String>("all") // "all", "movie", "tv"

    val searchResults: LiveData<List<TmdbResult>> = MediatorLiveData<List<TmdbResult>>().apply {
        addSource(_allResults) { results ->
            value = filterResults(results, _currentFilter.value ?: "all")
        }
        addSource(_currentFilter) { filter ->
            value = filterResults(_allResults.value ?: emptyList(), filter)
        }
    }

    private fun filterResults(results: List<TmdbResult>, filter: String): List<TmdbResult> {
        return when (filter) {
            "movie" -> results.filter { it.mediaType == "movie" }
            "tv" -> results.filter { it.mediaType == "tv" }
            else -> results
        }
    }

    fun setFilter(filter: String) {
        _currentFilter.value = filter
    }

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private var searchJob: Job? = null
    private var lastQuery: String = ""

    fun search(query: String) {
        if (query == lastQuery) return
        lastQuery = query

        searchJob?.cancel()
        if (query.length < 2) {
            _allResults.value = emptyList()
            return
        }

        searchJob = viewModelScope.launch {
            delay(300) // Debounce
            _isLoading.value = true
            _error.value = null
            try {
                val response = repository.searchMulti(query)
                if (response.isSuccessful) {
                    _allResults.value = response.body()?.results ?: emptyList()
                    if (query.isNotBlank()) {
                        repository.insertSearch(query)
                        loadHistory()
                    }
                } else {
                    _error.value = "Erreur: ${response.code()}"
                }
            } catch (e: Exception) {
                _error.value = "Erreur réseau: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private val _history = MutableLiveData<List<String>>()
    val history: LiveData<List<String>> = _history

    fun loadHistory() {
        viewModelScope.launch {
            val recent = repository.getRecentSearches().map { it.query }
            _history.value = recent
        }
    }
}

class MainViewModelFactory(private val repository: MainRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
