package com.example.moviediary

import com.example.moviediary.data.Movie
import com.example.moviediary.data.MovieNight
import com.example.moviediary.data.MoviesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** In-memory repository for unit tests - no database needed. */
class FakeMoviesRepository : MoviesRepository {

    private val movies = MutableStateFlow<List<Movie>>(emptyList())
    private val nights = MutableStateFlow<List<MovieNight>>(emptyList())
    private var nextMovieId = 1
    private var nextNightId = 1

    override fun getAllMoviesStream(): Flow<List<Movie>> = movies
    override fun getWatchlistStream(): Flow<List<Movie>> = movies.map { list -> list.filter { !it.watched } }
    override fun getWatchedStream(): Flow<List<Movie>> = movies.map { list -> list.filter { it.watched } }
    override fun getMovieStream(id: Int): Flow<Movie?> = movies.map { list -> list.find { it.id == id } }
    override suspend fun getMovie(id: Int): Movie? = movies.value.find { it.id == id }

    override suspend fun insertMovie(movie: Movie): Long {
        val withId = movie.copy(id = nextMovieId++)
        movies.value = movies.value + withId
        return withId.id.toLong()
    }

    override suspend fun updateMovie(movie: Movie) {
        movies.value = movies.value.map { if (it.id == movie.id) movie else it }
    }

    override suspend fun deleteMovie(movie: Movie) {
        movies.value = movies.value.filter { it.id != movie.id }
    }

    override fun getAllMovieNightsStream(): Flow<List<MovieNight>> = nights
    override suspend fun getMovieNight(id: Int): MovieNight? = nights.value.find { it.id == id }

    override suspend fun insertMovieNight(movieNight: MovieNight): Long {
        val withId = movieNight.copy(id = nextNightId++)
        nights.value = nights.value + withId
        return withId.id.toLong()
    }

    override suspend fun updateMovieNight(movieNight: MovieNight) {
        nights.value = nights.value.map { if (it.id == movieNight.id) movieNight else it }
    }

    override suspend fun deleteMovieNight(movieNight: MovieNight) {
        nights.value = nights.value.filter { it.id != movieNight.id }
    }

    override suspend fun deleteMovieNightsOlderThan(time: Long): Int {
        val before = nights.value.size
        nights.value = nights.value.filter { it.dateTime >= time }
        return before - nights.value.size
    }

    // Helper for tests to read what was saved
    fun allMovies(): List<Movie> = movies.value
}
