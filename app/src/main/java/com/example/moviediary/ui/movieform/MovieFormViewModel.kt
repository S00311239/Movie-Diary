package com.example.moviediary.ui.movieform

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviediary.data.Movie
import com.example.moviediary.data.MoviesRepository
import com.example.moviediary.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What the user typed in the form. Everything is a String because TextFields work with text. */
data class MovieFormUiState(
    val title: String = "",
    val genre: String = "",
    val year: String = "",
    val suggestedBy: String = "",
    val description: String = "",
    val isEditing: Boolean = false,
    // Only show red errors after the user presses Save once
    val showErrors: Boolean = false
) {
    val titleError: Boolean get() = title.isBlank()
    val yearError: Boolean get() {
        val number = year.toIntOrNull() ?: return true
        return number !in 1888..2100
    }
    val isValid: Boolean get() = !titleError && !yearError
}

/**
 * Used for BOTH "Add movie" (CREATE) and "Edit movie" (UPDATE).
 * If the route has a movieId we are editing, if not we are adding.
 */
class MovieFormViewModel(
    savedStateHandle: SavedStateHandle,
    private val moviesRepository: MoviesRepository
) : ViewModel() {

    private val movieId: Int? = savedStateHandle.get<Int>(Routes.MOVIE_ID_ARG)
    private var originalMovie: Movie? = null

    private val _uiState = MutableStateFlow(MovieFormUiState(isEditing = movieId != null))
    val uiState: StateFlow<MovieFormUiState> = _uiState.asStateFlow()

    init {
        // Editing: load the existing movie and fill in the form
        if (movieId != null) {
            viewModelScope.launch {
                val movie = moviesRepository.getMovie(movieId)
                if (movie != null) {
                    originalMovie = movie
                    _uiState.value = MovieFormUiState(
                        title = movie.title,
                        genre = movie.genre,
                        year = movie.year.toString(),
                        suggestedBy = movie.suggestedBy,
                        description = movie.description,
                        isEditing = true
                    )
                }
            }
        }
    }

    // One function per field: called every time the user types
    fun updateTitle(value: String) = _uiState.update { it.copy(title = value) }
    fun updateGenre(value: String) = _uiState.update { it.copy(genre = value) }
    fun updateYear(value: String) = _uiState.update { it.copy(year = value) }
    fun updateSuggestedBy(value: String) = _uiState.update { it.copy(suggestedBy = value) }
    fun updateDescription(value: String) = _uiState.update { it.copy(description = value) }

    /**
     * Validates and saves. Returns true if saved, false if the form has errors.
     * suspend = the screen waits for the save to finish before going back.
     */
    suspend fun saveMovie(): Boolean {
        val state = _uiState.value
        if (!state.isValid) {
            _uiState.update { it.copy(showErrors = true) }
            return false
        }

        val original = originalMovie
        if (movieId != null && original == null) return false // edit data not loaded yet

        if (original == null) {
            // CREATE
            moviesRepository.insertMovie(
                Movie(
                    title = state.title.trim(),
                    genre = state.genre.trim(),
                    year = state.year.toInt(),
                    suggestedBy = state.suggestedBy.trim(),
                    description = state.description.trim()
                )
            )
        } else {
            // UPDATE - copy() keeps the id, photo and watched status
            moviesRepository.updateMovie(
                original.copy(
                    title = state.title.trim(),
                    genre = state.genre.trim(),
                    year = state.year.toInt(),
                    suggestedBy = state.suggestedBy.trim(),
                    description = state.description.trim()
                )
            )
        }
        return true
    }
}
