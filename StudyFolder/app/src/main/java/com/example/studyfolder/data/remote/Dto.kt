package com.example.studyfolder.data.remote

import kotlinx.serialization.Serializable

// Bentuk JSON dari/ke backend (fitur #8, Callista). Nama field sama dengan kolom di schema.prisma.

@Serializable
data class SubjectDto(
    val id: Int,
    val name: String,
    val color: String, // "Lime" | "Pink" | "Lavender" | "Yellow"
    val role: String = "owner", // peranmu di folder ini: owner | editor | viewer
    val memberCount: Int = 1,
    val inviteCode: String? = null, // hanya terisi kalau kamu pemiliknya
    val shareRole: String = "editor",
)

@Serializable
data class PhotoDto(
    val id: Int,
    val taskId: Int? = null, // foto bisa milik tugas, catatan, atau langsung folder
    val noteId: Int? = null,
    val subjectId: Int? = null,
    val source: String = "task", // "task" | "note" | "folder"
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
    val createdAt: String? = null,
    val doneAt: String? = null,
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

// ---------- Catatan (fitur #14, Michelle) ----------

@Serializable
data class NoteDto(
    val id: Int,
    val subjectId: Int,
    val title: String,
    val content: String,
    val createdAt: String,
    val updatedAt: String,
    val photos: List<PhotoDto> = emptyList(),
)

@Serializable
data class CreateNoteRequest(val subjectId: Int, val title: String, val content: String)

@Serializable
data class UpdateNoteRequest(val subjectId: Int? = null, val title: String? = null, val content: String? = null)

// ---------- Hari buka aplikasi untuk streak (Angel) ----------

@Serializable
data class ActivityRequest(val date: String) // "YYYY-MM-DD"

// ---------- Login (Angel) ----------

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class RegisterRequest(val name: String, val email: String, val password: String)

@Serializable
data class UserDto(val id: Int, val name: String, val email: String)

@Serializable
data class AuthResponseDto(val accessToken: String, val user: UserDto)

// ---------- Bagikan folder (Callista) ----------

@Serializable
data class ShareRequest(val role: String) // "viewer" (bisa lihat) | "editor" (bisa menambah)

@Serializable
data class JoinRequest(val code: String)

@Serializable
data class MemberDto(val userId: Int, val name: String, val role: String)
