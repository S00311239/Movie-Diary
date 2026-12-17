package com.example.moviediary.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.moviediary.MovieDiaryApplication
import com.example.moviediary.ui.camera.CameraViewModel
import com.example.moviediary.ui.detail.MovieDetailViewModel
import com.example.moviediary.ui.diary.DiaryViewModel
import com.example.moviediary.ui.home.HomeViewModel
import com.example.moviediary.ui.movieform.MovieFormViewModel
import com.example.moviediary.ui.planner.PlannerViewModel
import com.example.moviediary.ui.watchlist.WatchlistViewModel

/**
 * One factory that knows how to build every ViewModel in the app (Inventory codelab pattern).
 * ViewModels need the repository, so the factory gets it from the AppContainer.
 * createSavedStateHandle() gives a ViewModel the navigation arguments (e.g. movieId).
 */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { HomeViewModel(movieDiaryApplication().container.moviesRepository) }
        initializer { WatchlistViewModel(movieDiaryApplication().container.moviesRepository) }
        initializer {
            MovieFormViewModel(this.createSavedStateHandle(), movieDiaryApplication().container.moviesRepository)
        }
        initializer {
            MovieDetailViewModel(this.createSavedStateHandle(), movieDiaryApplication().container.moviesRepository)
        }
        initializer { DiaryViewModel(movieDiaryApplication().container.moviesRepository) }
        initializer {
            PlannerViewModel(
                movieDiaryApplication().container.moviesRepository,
                movieDiaryApplication().container.reminderScheduler
            )
        }
        initializer {
            CameraViewModel(this.createSavedStateHandle(), movieDiaryApplication().container.moviesRepository)
        }
    }
}

/** Helper: gets our Application object from the CreationExtras. */
fun CreationExtras.movieDiaryApplication(): MovieDiaryApplication =
    (this[AndroidViewModelFactory.APPLICATION_KEY] as MovieDiaryApplication)
