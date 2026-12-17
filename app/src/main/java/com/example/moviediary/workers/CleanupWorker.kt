package com.example.moviediary.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.moviediary.MovieDiaryApplication
import java.util.concurrent.TimeUnit

/**
 * Periodic background task: deletes movie nights older than one day
 * so the planner list does not fill up with past nights.
 */
class CleanupWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val repository = (applicationContext as MovieDiaryApplication).container.moviesRepository
            val oneDayAgo = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1)
            val deleted = repository.deleteMovieNightsOlderThan(oneDayAgo)
            Log.d(TAG, "Deleted $deleted old movie nights")
            // Output data can be seen in Android Studio's Background Task Inspector
            Result.success(workDataOf(KEY_DELETED_COUNT to deleted))
        } catch (e: Exception) {
            Log.e(TAG, "Cleanup failed", e)
            Result.retry() // try again later
        }
    }

    companion object {
        const val KEY_DELETED_COUNT = "deleted_count"
        private const val TAG = "CleanupWorker"
    }
}
