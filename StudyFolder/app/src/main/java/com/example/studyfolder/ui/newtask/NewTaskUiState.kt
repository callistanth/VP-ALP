package com.example.studyfolder.ui.newtask

import com.example.studyfolder.data.model.Subject
import java.time.LocalDateTime

/** Semua yang ditampilkan form Tugas baru. */
data class NewTaskUiState(
    val subjects: List<Subject> = emptyList(),
    val photoPaths: List<String> = emptyList(),
    val selectedSubjectId: Int? = null,
    val title: String = "",
    val deadline: LocalDateTime = LocalDateTime.now().plusDays(1).withHour(23).withMinute(59).withSecond(0).withNano(0),
    val addToCalendar: Boolean = true,
    val remindMe: Boolean = true,
    val errorMessage: String? = null,
) {
    /** Tombol Simpan aktif kalau folder dan judul sudah diisi. */
    val canSave: Boolean
        get() = selectedSubjectId != null && title.isNotBlank()
}
