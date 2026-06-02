package com.example.aero.core.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun departureMillis(date: String, departureTime: String): Long {
    val parsedDate = parseDate(date.trim()) ?: return System.currentTimeMillis()
    val parsedTime = parseTime(departureTime.trim()) ?: return parsedDate.time

    return Calendar.getInstance(TimeZone.getTimeZone("UTC"), Locale.ENGLISH).apply {
        time = parsedDate
        set(Calendar.HOUR_OF_DAY, parsedTime[0])
        set(Calendar.MINUTE, parsedTime[1])
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

fun durationMillis(duration: String): Long {
    val hours = Regex("""(\d+)\s*h""").find(duration)?.groupValues?.get(1)?.toLongOrNull() ?: 2L
    val minutes = Regex("""(\d+)\s*m""").find(duration)?.groupValues?.get(1)?.toLongOrNull() ?: 0L
    return ((hours * 60L) + minutes).coerceAtLeast(30L) * 60_000L
}

private fun parseDate(date: String): Date? {
    val patterns = listOf(
        "EEE, d MMM yyyy",
        "EEE, dd MMM yyyy",
        "d MMM yyyy",
        "dd MMM yyyy",
        "MMM d yyyy",
        "MMM dd yyyy",
        "yyyy-MM-dd",
        "dd/MM/yyyy",
        "MM/dd/yyyy"
    )

    return patterns.firstNotNullOfOrNull { pattern ->
        runCatching {
            SimpleDateFormat(pattern, Locale.ENGLISH).apply {
                isLenient = false
                timeZone = TimeZone.getTimeZone("UTC")
            }.parse(date)
        }.getOrNull()
    }
}

private fun parseTime(time: String): IntArray? {
    val patterns = listOf("HH:mm", "H:mm", "hh:mm a", "h:mm a")
    for (pattern in patterns) {
        val parsedTime = runCatching {
            SimpleDateFormat(pattern, Locale.ENGLISH).apply {
                isLenient = false
                timeZone = TimeZone.getTimeZone("UTC")
            }.parse(time)
        }.getOrNull() ?: continue

        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"), Locale.ENGLISH).apply {
            setTime(parsedTime)
        }
        return intArrayOf(calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE))
    }
    return null
}


