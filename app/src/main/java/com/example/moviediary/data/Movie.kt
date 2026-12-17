package com.example.moviediary.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity = one table in the Room database.
 * Each Movie object is one row in the "movies" table.
 */
@Entity(tableName = "movies")
data class Movie(
    // autoGenerate = Room picks the id for us (1, 2, 3 ...) when we insert
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val genre: String,
    val year: Int,
    val suggestedBy: String,
    val description: String,
    // Path to the photo taken with CameraX (null = no photo yet)
    val photoPath: String? = null,
    // false = on the watchlist, true = in the diary
    val watched: Boolean = false,
    // When the movie was marked as watched (milliseconds), null if not watched
    val watchedDate: Long? = null
)
