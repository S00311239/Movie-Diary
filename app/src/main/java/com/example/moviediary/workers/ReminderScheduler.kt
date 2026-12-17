package com.example.moviediary.workers

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.moviediary.data.MovieNight
import java.util.concurrent.TimeUnit

/**
 * Wraps all WorkManager calls in one place (like WorkManagerBluromaticRepository in the codelab).
 */
class ReminderScheduler(context: Context) {

    private val workManager = WorkManager.getInstance(context)

    /**
     * One-time work: show a notification 30 minutes before the movie night.
     * If the night is less than 30 minutes away the reminder shows straight away.
     */
    fun scheduleReminder(movieNight: MovieNight) {
        val now = System.currentTimeMillis()
        if (movieNight.dateTime < now) return // night is in the past, nothing to remind

        val remindAt = movieNight.dateTime - TimeUnit.MINUTES.toMillis(REMIND_MINUTES_BEFORE)
        val delay = (remindAt - now).coerceAtLeast(0)

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            // Pass the movie night id to the worker
            .setInputData(workDataOf(ReminderWorker.KEY_MOVIE_NIGHT_ID to movieNight.id))
            .build()

        // Unique work: if the same night is scheduled again, REPLACE the old request
        workManager.enqueueUniqueWork(reminderName(movieNight.id), ExistingWorkPolicy.REPLACE, request)
    }

    /** Called when the reminder switch is turned off or the night is deleted. */
    fun cancelReminder(movieNightId: Int) {
        workManager.cancelUniqueWork(reminderName(movieNightId))
    }

    /**
     * Periodic work: once a day delete movie nights that are more than a day old.
     * Constraint: only run when the battery is not low (cleanup is not urgent).
     */
    fun scheduleDailyCleanup() {
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        val request = PeriodicWorkRequestBuilder<CleanupWorker>(1, TimeUnit.DAYS)
            .setConstraints(constraints)
            .build()

        // KEEP = if it is already scheduled, don't restart it every time the app opens
        workManager.enqueueUniquePeriodicWork(CLEANUP_WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    private fun reminderName(movieNightId: Int) = "movie_night_reminder_$movieNightId"

    companion object {
        const val REMIND_MINUTES_BEFORE = 30L
        const val CLEANUP_WORK_NAME = "cleanup_old_movie_nights"
    }
}
