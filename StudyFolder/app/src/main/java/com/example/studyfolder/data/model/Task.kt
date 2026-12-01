package com.example.studyfolder.data.model

import java.time.LocalDateTime

data class Task(
    val id: Int,
    val subjectId: Int,
    val title: String,
    val deadline: LocalDateTime,
    val photoPaths: List<String> = emptyList(),
    val isDone: Boolean = false,
)