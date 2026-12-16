package com.example.studyfolder.data.model

import java.time.LocalDateTime

/** Satu catatan teks di dalam folder mata kuliah (fitur #14). */
data class Note(
    val id: Int,
    val subjectId: Int,
    val title: String,
    val content: String,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val photoPaths: List<String> = emptyList(), // URL foto lampiran
    val photoIds: List<Int> = emptyList(),
)
