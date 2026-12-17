package com.example.moviediary

import android.app.Application
import com.example.moviediary.data.AppContainer
import com.example.moviediary.data.AppDataContainer

/**
 * Custom Application class (registered in AndroidManifest.xml with android:name).
 * It is created before any screen, so it is the place to build the AppContainer.
 */
class MovieDiaryApplication : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppDataContainer(this)
        // Start the daily background cleanup of old movie nights (WorkManager)
        container.reminderScheduler.scheduleDailyCleanup()
    }
}
