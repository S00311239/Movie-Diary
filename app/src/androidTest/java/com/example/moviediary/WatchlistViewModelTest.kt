package com.example.moviediary

import com.example.moviediary.data.Movie
import com.example.moviediary.ui.watchlist.WatchlistViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Local unit tests for the watchlist (READ + search filter). */
@OptIn(ExperimentalCoroutinesApi::class)
class WatchlistViewModelTest {

    @get:Rule
    val testDispatcherRule = TestDispatcherRule()

    private fun movie(title: String, watched: Boolean = false) =
        Movie(title = title, genre = "", year = 2000, suggestedBy = "", description = "", watched = watched)

    @Test
    fun watchlist_excludesWatchedMovies() = runTest {
        val repository = FakeMoviesRepository()
        repository.insertMovie(movie("Alien"))
        repository.insertMovie(movie("Up", watched = true))
        val viewModel = WatchlistViewModel(repository)

        // uiState uses WhileSubscribed, so something must collect it during the test
        val job = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect { } }

        assertEquals(listOf("Alien"), viewModel.uiState.value.movies.map { it.title })
        job.cancel()
    }

    @Test
    fun search_filtersByTitleIgnoringCase() = runTest {
        val repository = FakeMoviesRepository()
        repository.insertMovie(movie("Alien"))
        repository.insertMovie(movie("Aliens"))
        repository.insertMovie(movie("Up"))
        val viewModel = WatchlistViewModel(repository)
        val job = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect { } }

        viewModel.onSearchChange("ALIEN")

        assertEquals(listOf("Alien", "Aliens"), viewModel.uiState.value.movies.map { it.title })
        job.cancel()
    }
}
