package com.example.studyfolder.ui.components

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAccessor
import java.util.Locale

private val IndonesianLocale: Locale = Locale.forLanguageTag("id-ID")

/** Format tanggal/jam dalam Bahasa Indonesia, mis. pattern "EEEE, d MMM" -> "Senin, 30 Nov". */
fun formatIndo(value: TemporalAccessor, pattern: String): String =
    DateTimeFormatter.ofPattern(pattern, IndonesianLocale).format(value)

/** Label deadline singkat: "Terlambat", jam (kalau hari ini), atau hari + tanggal. */
fun deadlineLabel(deadline: LocalDateTime, now: LocalDateTime): String {
    return if (deadline.isBefore(now)) {
        "Terlambat"
    } else if (deadline.toLocalDate() == now.toLocalDate()) {
        formatIndo(deadline, "HH:mm")
    } else {
        formatIndo(deadline, "EEE, d MMM")
    }
}
