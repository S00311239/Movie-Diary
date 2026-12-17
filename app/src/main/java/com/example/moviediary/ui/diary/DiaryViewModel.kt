package com.example.moviediary.ui.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviediary.data.Movie
import com.example.moviediary.data.MoviesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class DiaryUiState(val movies: List<Movie> = emptyList()) {
    // Computed from the list, so it is always correct
    val totalWatched: Int get() = movies.size
}

class DiaryViewModel(moviesRepository: MoviesRepository) : ViewModel() {

    /** READ: watched movies only. map{} wraps the list in a DiaryUiState. */
    val uiState: StateFlow<DiaryUiState> = moviesRepository.getWatchedStream()
        .map { DiaryUiState(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DiaryUiState()
        )
}
