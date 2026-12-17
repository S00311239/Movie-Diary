package com.example.moviediary.ui.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviediary.data.Movie
import com.example.moviediary.data.MovieNight
import com.example.moviediary.data.MoviesRepository
import com.example.moviediary.util.combineDateAndTime
import com.example.moviediary.workers.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** A movie night plus the movie's title, ready to show in the list. */
data class NightWithMovie(val night: MovieNight, val movieTitle: String)

data class PlannerUiState(
    val watchlist: List<Movie> = emptyList(),
    val nights: List<NightWithMovie> = emptyList()
)

/** What the user has picked in the "Create a movie night" form. */
data class PlannerFormState(
    val selectedMovieId: Int? = null,
    val dateMillis: Long? = null,
    val hour: Int? = null,
    val minute: Int? = null,
    val reminderOn: Boolean = true,
    val errorMessage: String? = null
)

class PlannerViewModel(
    private val moviesRepository: MoviesRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    /** READ: watchlist (for the dropdown) + all movie nights with their movie titles. */
    val uiState: StateFlow<PlannerUiState> =
        combine(
            moviesRepository.getWatchlistStream(),
            moviesRepository.getAllMoviesStream(),
            moviesRepository.getAllMovieNightsStream()
        ) { watchlist, allMovies, nights ->
            PlannerUiState(
                watchlist = watchlist,
                nights = nights.map { night ->
                    NightWithMovie(night, allMovies.find { it.id == night.movieId }?.title ?: "Unknown movie")
                }
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PlannerUiState()
        )

    private val _form = MutableStateFlow(PlannerFormState())
    val form: StateFlow<PlannerFormState> = _form.asStateFlow()

    fun selectMovie(movieId: Int) = _form.update { it.copy(selectedMovieId = movieId, errorMessage = null) }
    fun setDate(dateMillis: Long) = _form.update { it.copy(dateMillis = dateMillis, errorMessage = null) }
    fun setTime(hour: Int, minute: Int) = _form.update { it.copy(hour = hour, minute = minute, errorMessage = null) }
    fun setReminder(on: Boolean) = _form.update { it.copy(reminderOn = on) }

    /** CREATE a movie night, then schedule the WorkManager reminder. */
    fun saveMovieNight() {
        val form = _form.value
        val movieId = form.selectedMovieId
        val date = form.dateMillis
        val hour = form.hour
        val minute = form.minute

        // Validation
        if (movieId == null || date == null || hour == null || minute == null) {
            _form.update { it.copy(errorMessage = "Choose a movie, a date and a time.") }
            return
        }
        val dateTime = combineDateAndTime(date, hour, minute)
        if (dateTime < System.currentTimeMillis()) {
            _form.update { it.copy(errorMessage = "That time has already passed. Pick a later time.") }
            return
        }

        viewModelScope.launch {
            val newNight = MovieNight(movieId = movieId, dateTime = dateTime, reminderOn = form.reminderOn)
            // insert returns the new row id, which the worker needs
            val newId = moviesRepository.insertMovieNight(newNight).toInt()
            if (form.reminderOn) {
                reminderScheduler.scheduleReminder(newNight.copy(id = newId))
            }
            _form.value = PlannerFormState() // clear the form
        }
    }

    /** UPDATE: switch the reminder on or off for an existing night. */
    fun toggleReminder(night: MovieNight) {
        val updated = night.copy(reminderOn = !night.reminderOn)
        viewModelScope.launch {
            moviesRepository.updateMovieNight(updated)
            if (updated.reminderOn) {
                reminderScheduler.scheduleReminder(updated)
            } else {
                reminderScheduler.cancelReminder(updated.id)
            }
        }
    }

    /** DELETE a movie night and cancel its reminder. */
    fun deleteMovieNight(night: MovieNight) {
        viewModelScope.launch {
            moviesRepository.deleteMovieNight(night)
            reminderScheduler.cancelReminder(night.id)
        }
    }
}
