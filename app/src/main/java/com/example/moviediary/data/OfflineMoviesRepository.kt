package com.example.moviediary.data

import kotlinx.coroutines.flow.Flow

/**
 * The real repository. "Offline" because all data is stored on the phone with Room.
 * Every function simply passes the call to the right DAO.
 */
class OfflineMoviesRepository(
    private val movieDao: MovieDao,
    private val movieNightDao: MovieNightDao
) : MoviesRepository {

    override fun getAllMoviesStream(): Flow<List<Movie>> = movieDao.getAllMovies()
    override fun getWatchlistStream(): Flow<List<Movie>> = movieDao.getWatchlist()
    override fun getWatchedStream(): Flow<List<Movie>> = movieDao.getWatched()
    override fun getMovieStream(id: Int): Flow<Movie?> = movieDao.getMovieStream(id)
    override suspend fun getMovie(id: Int): Movie? = movieDao.getMovie(id)
    override suspend fun insertMovie(movie: Movie): Long = movieDao.insert(movie)
    override suspend fun updateMovie(movie: Movie) = movieDao.update(movie)

    override suspend fun deleteMovie(movie: Movie) {
        // Delete the movie's planned nights first so nothing points to a missing movie
        movieNightDao.deleteForMovie(movie.id)
        movieDao.delete(movie)
    }

    override fun getAllMovieNightsStream(): Flow<List<MovieNight>> = movieNightDao.getAllMovieNights()
    override suspend fun getMovieNight(id: Int): MovieNight? = movieNightDao.getMovieNight(id)
    override suspend fun insertMovieNight(movieNight: MovieNight): Long = movieNightDao.insert(movieNight)
    override suspend fun updateMovieNight(movieNight: MovieNight) = movieNightDao.update(movieNight)
    override suspend fun deleteMovieNight(movieNight: MovieNight) = movieNightDao.delete(movieNight)
    override suspend fun deleteMovieNightsOlderThan(time: Long): Int = movieNightDao.deleteOlderThan(time)
}
