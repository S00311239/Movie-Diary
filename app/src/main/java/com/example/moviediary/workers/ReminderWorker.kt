package com.example.moviediary.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.moviediary.MovieDiaryApplication
import com.example.moviediary.util.formatDateTime

/**
 * Runs in the background when the reminder time arrives and shows a notification.
 * CoroutineWorker lets us call suspend functions (the repository) inside doWork().
 */
class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val movieNightId = inputData.getInt(KEY_MOVIE_NIGHT_ID, -1)
        if (movieNightId == -1) {
            Log.e(TAG, "No movie night id was passed to the worker")
            return Result.failure()
        }

        val repository = (applicationContext as MovieDiaryApplication).container.moviesRepository
        val movieNight = repository.getMovieNight(movieNightId)

        // The night was deleted or the reminder was switched off: nothing to do, but not an error
        if (movieNight == null || !movieNight.reminderOn) {
            Log.d(TAG, "Movie night $movieNightId deleted or reminder off - skipping")
            return Result.success()
        }

        val movieTitle = repository.getMovie(movieNight.movieId)?.title ?: "your movie"
        showReminderNotification(
            context = applicationContext,
            title = "Movie night soon!",
            message = "$movieTitle starts at ${formatDateTime(movieNight.dateTime)}. Get the popcorn ready."
        )
        Log.d(TAG, "Reminder shown for movie night $movieNightId")
        return Result.success()
    }

    companion object {
        const val KEY_MOVIE_NIGHT_ID = "movie_night_id"
        private const val TAG = "ReminderWorker"
    }
}
