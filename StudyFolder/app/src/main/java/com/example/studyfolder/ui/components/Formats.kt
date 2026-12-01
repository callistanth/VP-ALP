package com.example.studyfolder.ui.components

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAccessor
import java.util.Locale

private val IndonesianLocale: Locale = Locale.forLanguageTag("id-ID")

fun formatIndo(value: TemporalAccessor, pattern: String): String =
    DateTimeFormatter.ofPattern(pattern, IndonesianLocale).format(value)

fun deadlineLabel(deadline: LocalDateTime, now: LocalDateTime): String {
    return if (deadline.isBefore(now)) {
        "Terlambat"
    } else if (deadline.toLocalDate() == now.toLocalDate()) {
        formatIndo(deadline, "HH:mm")
    } else {
        formatIndo(deadline, "EEE, d MMM")
    }
}