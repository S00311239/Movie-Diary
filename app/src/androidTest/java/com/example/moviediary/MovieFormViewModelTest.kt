package com.example.moviediary

import androidx.lifecycle.SavedStateHandle
import com.example.moviediary.data.Movie
import com.example.moviediary.ui.movieform.MovieFormViewModel
import com.example.moviediary.ui.navigation.Routes
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Local unit tests for the add/edit form logic (validation + CREATE + UPDATE). */
class MovieFormViewModelTest {

    @get:Rule
    val testDispatcherRule = TestDispatcherRule()

    @Test
    fun saveMovie_blankTitle_isNotSavedAndShowsErrors() = runTest {
        val repository = FakeMoviesRepository()
        val viewModel = MovieFormViewModel(SavedStateHandle(), repository)
        viewModel.updateYear("1999")

        val saved = viewModel.saveMovie()

        assertFalse(saved)
        assertTrue(viewModel.uiState.value.showErrors)
        assertTrue(repository.allMovies().isEmpty())
    }

    @Test
    fun saveMovie_invalidYear_isNotSaved() = runTest {
        val repository = FakeMoviesRepository()
        val viewModel = MovieFormViewModel(SavedStateHandle(), repository)
        viewModel.updateTitle("Alien")
        viewModel.updateYear("12")

        assertFalse(viewModel.saveMovie())
        assertTrue(viewModel.uiState.value.yearError)
    }

    @Test
    fun saveMovie_validInput_insertsMovie() = runTest {
        val repository = FakeMoviesRepository()
        val viewModel = MovieFormViewModel(SavedStateHandle(), repository)
        viewModel.updateTitle("  Alien  ")
        viewModel.updateGenre("Sci-fi")
        viewModel.updateYear("1979")

        assertTrue(viewModel.saveMovie())
        assertEquals(1, repository.allMovies().size)
        assertEquals("Alien", repository.allMovies()[0].title) // spaces trimmed
        assertEquals(1979, repository.allMovies()[0].year)
    }

    @Test
    fun editMode_loadsMovieAndUpdatesIt() = runTest {
        val repository = FakeMoviesRepository()
        repository.insertMovie(Movie(title = "Up", genre = "Animation", year = 2009, suggestedBy = "Ana", description = ""))

        // Simulate the route movie_edit/1
        val viewModel = MovieFormViewModel(SavedStateHandle(mapOf(Routes.MOVIE_ID_ARG to 1)), repository)
        assertEquals("Up", viewModel.uiState.value.title)
        assertTrue(viewModel.uiState.value.isEditing)

        viewModel.updateTitle("Up (2009)")
        assertTrue(viewModel.saveMovie())

        assertEquals(1, repository.allMovies().size) // updated, not duplicated
        assertEquals("Up (2009)", repository.allMovies()[0].title)
        assertEquals("Ana", repository.allMovies()[0].suggestedBy)
    }
}
