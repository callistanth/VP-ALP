package com.example.studyfolder.ui.notes

import com.example.studyfolder.data.model.Subject

/** Halaman tulis / ubah catatan (fitur #14, Michelle). */
data class NoteEditorUiState(
    val subjects: List<Subject> = emptyList(),
    val subjectId: Int? = null,
    val title: String = "",
    val content: String = "",
    val photoPaths: List<String> = emptyList(), // URL (catatan lama) atau path file (dari kamera)
    val isNew: Boolean = true,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val isFinished: Boolean = false, // true setelah disimpan / dihapus, halaman lalu kembali
) {
    val canSave: Boolean
        get() = subjectId != null && title.isNotBlank() && !isSaving
}
