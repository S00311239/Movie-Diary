package com.example.moviediary.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** DAO for the movie_nights table. Same idea as MovieDao. */
@Dao
interface MovieNightDao {

    @Insert
    suspend fun insert(movieNight: MovieNight): Long

    @Update
    suspend fun update(movieNight: MovieNight)

    @Delete
    suspend fun delete(movieNight: MovieNight)

    // Ordered by date so the first one in the future is the "next" movie night
    @Query("SELECT * FROM movie_nights ORDER BY dateTime ASC")
    fun getAllMovieNights(): Flow<List<MovieNight>>

    @Query("SELECT * FROM movie_nights WHERE id = :id")
    suspend fun getMovieNight(id: Int): MovieNight?

    // When a movie is deleted, its movie nights are deleted too
    @Query("DELETE FROM movie_nights WHERE movieId = :movieId")
    suspend fun deleteForMovie(movieId: Int)

    // Used by the CleanupWorker. Returns how many rows were deleted
    @Query("DELETE FROM movie_nights WHERE dateTime < :time")
    suspend fun deleteOlderThan(time: Long): Int
}
