package com.example.moviediary.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviediary.data.Movie
import com.example.moviediary.data.MoviesRepository
import com.example.moviediary.ui.navigation.Routes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MovieDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val moviesRepository: MoviesRepository
) : ViewModel() {

    // The movie id comes from the navigation route "movie_detail/{movieId}"
    private val movieId: Int = checkNotNull(savedStateHandle[Routes.MOVIE_ID_ARG])

    /** READ: the movie, updated live (e.g. after editing or taking a photo). null while loading. */
    val uiState: StateFlow<Movie?> = moviesRepository.getMovieStream(movieId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    /** UPDATE: move between watchlist and diary. */
    fun toggleWatched() {
        val movie = uiState.value ?: return
        viewModelScope.launch {
            val nowWatched = !movie.watched
            moviesRepository.updateMovie(
                movie.copy(
                    watched = nowWatched,
                    watchedDate = if (nowWatched) System.currentTimeMillis() else null
                )
            )
        }
    }

    /** DELETE. suspend so the screen can wait, then navigate back. */
    suspend fun deleteMovie() {
        val movie = uiState.value ?: return
        moviesRepository.deleteMovie(movie)
    }
}
