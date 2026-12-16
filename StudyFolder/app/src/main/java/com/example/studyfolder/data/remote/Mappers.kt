package com.example.studyfolder.data.remote

import com.example.studyfolder.data.model.Member
import com.example.studyfolder.data.model.FolderPhoto
import com.example.studyfolder.data.model.FolderColor
import com.example.studyfolder.data.model.Note
import com.example.studyfolder.data.model.Subject
import com.example.studyfolder.data.model.Task
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

// Ubah DTO (bentuk JSON) jadi model yang dipakai UI, dan sebaliknya.

fun SubjectDto.toSubject(): Subject {
    // Kalau backend mengirim warna yang tidak dikenal, pakai Lime
    val folderColor = FolderColor.entries.find { it.name == color } ?: FolderColor.Lime
    return Subject(
        id = id,
        name = name,
        color = folderColor,
        role = role,
        memberCount = memberCount,
        inviteCode = inviteCode,
        shareRole = shareRole,
    )
}

fun TaskDto.toTask(): Task = Task(
    id = id,
    subjectId = subjectId,
    title = title,
    deadline = deadline.toLocalDateTime(),
    photoPaths = photos.map { ApiClient.fullUrl(it.url) },
    isDone = isDone,
    note = note,
    photoIds = photos.map { it.id },
    calendarEventId = calendarEventId?.toLongOrNull(),
    createdAt = createdAt?.toLocalDateTime(),
    doneAt = doneAt?.toLocalDateTime(),
)

fun NoteDto.toNote(): Note = Note(
    id = id,
    subjectId = subjectId,
    title = title,
    content = content,
    createdAt = createdAt.toLocalDateTime(),
    updatedAt = updatedAt.toLocalDateTime(),
    photoPaths = photos.map { ApiClient.fullUrl(it.url) },
    photoIds = photos.map { it.id },
)

fun PhotoDto.toFolderPhoto(): FolderPhoto = FolderPhoto(id = id, url = ApiClient.fullUrl(url), source = source)

/** Waktu di HP (zona lokal) -> teks ISO (UTC) untuk backend. */
fun LocalDateTime.toIsoString(): String = atZone(ZoneId.systemDefault()).toInstant().toString()

/** Teks ISO dari backend -> waktu di zona HP. */
fun String.toLocalDateTime(): LocalDateTime = Instant.parse(this).atZone(ZoneId.systemDefault()).toLocalDateTime()

fun MemberDto.toMember(): Member = Member(userId = userId, name = name, role = role)
