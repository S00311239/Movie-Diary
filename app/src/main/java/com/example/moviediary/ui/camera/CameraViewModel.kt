package com.example.moviediary.ui.camera

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.moviediary.data.MoviesRepository
import com.example.moviediary.ui.navigation.Routes

class CameraViewModel(
    savedStateHandle: SavedStateHandle,
    private val moviesRepository: MoviesRepository
) : ViewModel() {

    private val movieId: Int = checkNotNull(savedStateHandle[Routes.MOVIE_ID_ARG])

    /** UPDATE: store the photo's file path on the movie in Room. */
    suspend fun savePhoto(photoPath: String) {
        val movie = moviesRepository.getMovie(movieId) ?: return
        moviesRepository.updateMovie(movie.copy(photoPath = photoPath))
    }
}
