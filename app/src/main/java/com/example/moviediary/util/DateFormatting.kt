package com.example.moviediary.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Turns milliseconds into text like "Fri 18 Dec, 20:00". */
fun formatDateTime(millis: Long): String {
    return SimpleDateFormat("EEE d MMM, HH:mm", Locale.getDefault()).format(Date(millis))
}

/**
 * The Material 3 DatePicker gives the chosen day as midnight UTC,
 * so we format it in UTC to show the correct day.
 */
fun formatPickedDate(utcMillis: Long): String {
    val formatter = SimpleDateFormat("EEE d MMM yyyy", Locale.getDefault())
    formatter.timeZone = TimeZone.getTimeZone("UTC")
    return formatter.format(Date(utcMillis))
}

/** Joins the date from the DatePicker and the hour/minute from the TimePicker into one local time. */
fun combineDateAndTime(dateUtcMillis: Long, hour: Int, minute: Int): Long {
    val utcCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    utcCalendar.timeInMillis = dateUtcMillis

    val localCalendar = Calendar.getInstance()
    localCalendar.clear()
    localCalendar.set(
        utcCalendar.get(Calendar.YEAR),
        utcCalendar.get(Calendar.MONTH),
        utcCalendar.get(Calendar.DAY_OF_MONTH),
        hour,
        minute
    )
    return localCalendar.timeInMillis
}
