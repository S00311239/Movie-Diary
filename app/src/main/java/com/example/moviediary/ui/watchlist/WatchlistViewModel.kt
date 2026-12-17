package com.example.moviediary.ui.watchlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviediary.data.Movie
import com.example.moviediary.data.MoviesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class WatchlistUiState(val movies: List<Movie> = emptyList())

class WatchlistViewModel(moviesRepository: MoviesRepository) : ViewModel() {

    // What the user typed in the search box
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    /** READ: the watchlist from Room, filtered by the search text. */
    val uiState: StateFlow<WatchlistUiState> =
        combine(moviesRepository.getWatchlistStream(), _searchQuery) { movies, query ->
            val filtered = if (query.isBlank()) {
                movies
            } else {
                movies.filter { it.title.contains(query.trim(), ignoreCase = true) }
            }
            WatchlistUiState(filtered)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WatchlistUiState()
        )

    fun onSearchChange(newQuery: String) {
        _searchQuery.value = newQuery
    }
}
