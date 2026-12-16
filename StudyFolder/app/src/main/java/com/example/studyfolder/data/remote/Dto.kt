package com.example.studyfolder.data.remote

import kotlinx.serialization.Serializable

// Bentuk JSON dari/ke backend (fitur #8, Callista). Nama field sama dengan kolom di schema.prisma.

@Serializable
data class SubjectDto(
    val id: Int,
    val name: String,
    val color: String, // "Lime" | "Pink" | "Lavender" | "Yellow"
)

@Serializable
data class PhotoDto(
    val id: Int,
    val taskId: Int,
    val url: String, // mis. "/uploads/1733700000-123.jpg"
)

@Serializable
data class TaskDto(
    val id: Int,
    val subjectId: Int,
    val title: String,
    val deadline: String, // ISO, mis. "2026-12-10T16:59:00.000Z"
    val note: String? = null,
    val isDone: Boolean = false,
    val calendarEventId: String? = null,
    val photos: List<PhotoDto> = emptyList(),
)

@Serializable
data class CreateSubjectRequest(val name: String, val color: String)

/** Field yang null tidak ikut dikirim, jadi backend hanya mengubah yang diisi. */
@Serializable
data class UpdateSubjectRequest(val name: String? = null, val color: String? = null)

@Serializable
data class CreateTaskRequest(
    val subjectId: Int,
    val title: String,
    val deadline: String,
    val note: String? = null,
)

@Serializable
data class UpdateTaskRequest(
    val title: String? = null,
    val deadline: String? = null,
    val note: String? = null,
    val isDone: Boolean? = null,
    val calendarEventId: String? = null,
)
