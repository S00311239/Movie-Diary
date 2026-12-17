package com.example.moviediary.workers

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.moviediary.R

private const val CHANNEL_ID = "movie_night_reminders"

/**
 * Shows a notification (similar to makeStatusNotification in the Blur-O-Matic codelab).
 */
@SuppressLint("MissingPermission") // we check the permission ourselves below
fun showReminderNotification(context: Context, title: String, message: String) {
    // Android 13+ needs the POST_NOTIFICATIONS permission. If the user said no, stop here.
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
        != PackageManager.PERMISSION_GRANTED
    ) {
        return
    }

    // A notification channel is required on Android 8+ (our minSdk is 26, so always)
    val channel = NotificationChannel(CHANNEL_ID, "Movie night reminders", NotificationManager.IMPORTANCE_HIGH)
    channel.description = "Reminders before a planned movie night"
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    notificationManager.createNotificationChannel(channel)

    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_launcher_foreground)
        .setContentTitle(title)
        .setContentText(message)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .build()

    NotificationManagerCompat.from(context).notify(System.currentTimeMillis().toInt(), notification)
}
