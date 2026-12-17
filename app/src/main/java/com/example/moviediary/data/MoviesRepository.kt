package com.example.moviediary.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository interface: the ViewModels only talk to this, never to the DAOs directly.
 * Because it is an interface, the unit tests can use a fake version instead of a real database.
 */
interface MoviesRepository {
    // Movies
    fun getAllMoviesStream(): Flow<List<Movie>>
    fun getWatchlistStream(): Flow<List<Movie>>
    fun getWatchedStream(): Flow<List<Movie>>
    fun getMovieStream(id: Int): Flow<Movie?>
    suspend fun getMovie(id: Int): Movie?
    suspend fun insertMovie(movie: Movie): Long
    suspend fun updateMovie(movie: Movie)
    suspend fun deleteMovie(movie: Movie)

    // Movie nights
    fun getAllMovieNightsStream(): Flow<List<MovieNight>>
    suspend fun getMovieNight(id: Int): MovieNight?
    suspend fun insertMovieNight(movieNight: MovieNight): Long
    suspend fun updateMovieNight(movieNight: MovieNight)
    suspend fun deleteMovieNight(movieNight: MovieNight)
    suspend fun deleteMovieNightsOlderThan(time: Long): Int
}
