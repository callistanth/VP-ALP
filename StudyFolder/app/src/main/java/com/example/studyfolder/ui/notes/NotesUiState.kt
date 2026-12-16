package com.example.studyfolder.ui.notes

import com.example.studyfolder.data.model.FolderColor
import com.example.studyfolder.data.model.Note
import com.example.studyfolder.data.model.Subject

/** Satu kartu catatan di grid. */
data class NoteItemUi(
    val id: Int,
    val subjectId: Int,
    val title: String,
    val content: String,
    val subjectName: String,
    val color: FolderColor,
    val updatedLabel: String,
)

/** Semua yang ditampilkan layar Catatan (fitur #14, Michelle). */
data class NotesUiState(
    val notes: List<NoteItemUi> = emptyList(),
    val subjects: List<Subject> = emptyList(),
    val selectedSubjectId: Int? = null, // null = tampilkan semua folder
    val query: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

/** Ubah Note (data) jadi NoteItemUi (yang dipakai UI). */
fun Note.toItemUi(subjects: List<Subject>, updatedLabel: String): NoteItemUi {
    val subject = subjects.find { it.id == subjectId }
    return NoteItemUi(
        id = id,
        subjectId = subjectId,
        title = title,
        content = content,
        subjectName = subject?.name ?: "Tanpa folder",
        color = subject?.color ?: FolderColor.Lavender,
        updatedLabel = updatedLabel,
    )
}
