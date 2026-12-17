package com.example.moviediary.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviediary.data.Movie
import com.example.moviediary.data.MovieNight
import com.example.moviediary.data.MoviesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Everything the Home screen shows. */
data class HomeUiState(
    val nextNight: MovieNight? = null,
    val nextNightMovie: Movie? = null,
    val recentlyWatched: List<Movie> = emptyList(),
    val watchlist: List<Movie> = emptyList()
)

/** Result of "Pick a movie". movie = null means the watchlist was empty. */
data class PickResult(val movie: Movie?)

class HomeViewModel(moviesRepository: MoviesRepository) : ViewModel() {

    /**
     * combine() joins two database Flows into one HomeUiState.
     * stateIn() turns it into a StateFlow the UI can collect.
     * WhileSubscribed(5000) keeps it alive for 5 s during rotation so data isn't reloaded.
     */
    val uiState: StateFlow<HomeUiState> =
        combine(
            moviesRepository.getAllMoviesStream(),
            moviesRepository.getAllMovieNightsStream()
        ) { movies, nights ->
            val now = System.currentTimeMillis()
            // nights are sorted by date, so the first one in the future is the next one
            val next = nights.firstOrNull { it.dateTime >= now }
            HomeUiState(
                nextNight = next,
                nextNightMovie = movies.find { it.id == next?.movieId },
                recentlyWatched = movies.filter { it.watched }
                    .sortedByDescending { it.watchedDate ?: 0L }
                    .take(10),
                watchlist = movies.filter { !it.watched }
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState()
        )

    // Separate StateFlow for the "Tonight's pick" dialog
    private val _pickResult = MutableStateFlow<PickResult?>(null)
    val pickResult: StateFlow<PickResult?> = _pickResult.asStateFlow()

    /** Called by the "Pick a movie" button AND by shaking the phone. */
    fun pickRandomMovie() {
        _pickResult.value = PickResult(uiState.value.watchlist.randomOrNull())
    }

    fun dismissPick() {
        _pickResult.value = null
    }
}
