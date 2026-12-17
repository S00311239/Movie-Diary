package com.example.moviediary.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Second table: a planned movie night.
 * movieId links the night to a row in the movies table.
 */
@Entity(tableName = "movie_nights")
data class MovieNight(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val movieId: Int,
    // Date and time of the movie night in milliseconds
    val dateTime: Long,
    // If true, WorkManager shows a notification 30 minutes before
    val reminderOn: Boolean
)
