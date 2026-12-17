package com.example.moviediary.data

import android.content.Context
import com.example.moviediary.workers.ReminderScheduler

/**
 * App container for manual dependency injection (same pattern as the Inventory codelab).
 * It creates the repository and the reminder scheduler once, and the whole app shares them.
 */
interface AppContainer {
    val moviesRepository: MoviesRepository
    val reminderScheduler: ReminderScheduler
}

class AppDataContainer(private val context: Context) : AppContainer {

    // by lazy = only created the first time something uses it
    override val moviesRepository: MoviesRepository by lazy {
        val database = MovieDatabase.getDatabase(context)
        OfflineMoviesRepository(database.movieDao(), database.movieNightDao())
    }

    override val reminderScheduler: ReminderScheduler by lazy {
        ReminderScheduler(context)
    }
}
