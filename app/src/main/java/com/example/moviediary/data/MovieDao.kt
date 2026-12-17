package com.example.moviediary.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO = Data Access Object. Room writes the SQL code for these functions for us.
 * suspend functions run once (insert/update/delete).
 * Functions that return Flow keep emitting new lists whenever the table changes,
 * so the UI updates automatically.
 */
@Dao
interface MovieDao {

    // CREATE
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(movie: Movie): Long

    // UPDATE
    @Update
    suspend fun update(movie: Movie)

    // DELETE
    @Delete
    suspend fun delete(movie: Movie)

    // READ - one movie, updates live
    @Query("SELECT * FROM movies WHERE id = :id")
    fun getMovieStream(id: Int): Flow<Movie?>

    // READ - one movie, one time (used by the edit form and the worker)
    @Query("SELECT * FROM movies WHERE id = :id")
    suspend fun getMovie(id: Int): Movie?

    // READ - every movie
    @Query("SELECT * FROM movies ORDER BY title ASC")
    fun getAllMovies(): Flow<List<Movie>>

    // READ - only movies not watched yet (watchlist). Room stores Boolean as 0/1
    @Query("SELECT * FROM movies WHERE watched = 0 ORDER BY title ASC")
    fun getWatchlist(): Flow<List<Movie>>

    // READ - only watched movies (diary), newest first
    @Query("SELECT * FROM movies WHERE watched = 1 ORDER BY watchedDate DESC")
    fun getWatched(): Flow<List<Movie>>
}
