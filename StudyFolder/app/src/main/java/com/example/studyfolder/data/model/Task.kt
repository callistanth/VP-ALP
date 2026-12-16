package com.example.studyfolder.data.model

import java.time.LocalDateTime

/** Satu tugas di dalam folder mata kuliah. */
data class Task(
    val id: Int,
    val subjectId: Int,
    val title: String,
    val deadline: LocalDateTime,
    val photoPaths: List<String> = emptyList(), // 50%: berisi URL foto dari backend
    val isDone: Boolean = false,
    // ---- tambahan 50% ----
    val note: String? = null,
    val photoIds: List<Int> = emptyList(), // urutannya sama dengan photoPaths, untuk hapus foto
    val calendarEventId: Long? = null, // id acara di kalender HP (fitur #4)
    val createdAt: LocalDateTime? = null, // untuk streak dan XP
    val doneAt: LocalDateTime? = null, // kapan dicentang selesai
)
