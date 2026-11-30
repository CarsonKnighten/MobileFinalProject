package com.example.mobilefinalproject.strength.utils

import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

internal fun displayDate(time: Long): String = Instant.ofEpochMilli(time).atZone(ZoneId.systemDefault())
    .format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT))

internal fun displayWeight(weight: Double): String = NumberFormat.getNumberInstance().apply {
    maximumFractionDigits = 3
}.format(weight)

internal fun duration(millis: Long): String {
    val seconds = millis / 1000
    return if (seconds >= 3600) {
        String.format(Locale.getDefault(), "%d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60)
    } else {
        String.format(Locale.getDefault(), "%02d:%02d", seconds / 60, seconds % 60)
    }
}

