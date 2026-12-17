package com.example.moviediary.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * The Room database. Lists both entities (tables) and gives access to the DAOs.
 * Same singleton pattern as the Inventory app codelab: only one database
 * instance is ever created for the whole app.
 */
@Database(entities = [Movie::class, MovieNight::class], version = 1, exportSchema = false)
abstract class MovieDatabase : RoomDatabase() {

    abstract fun movieDao(): MovieDao
    abstract fun movieNightDao(): MovieNightDao

    companion object {
        // @Volatile = every thread always sees the latest value
        @Volatile
        private var Instance: MovieDatabase? = null

        fun getDatabase(context: Context): MovieDatabase {
            // If the database already exists return it, otherwise create it
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(context, MovieDatabase::class.java, "movie_database")
                    // If the version number changes, wipe and rebuild (fine for a student project)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
