package com.example.studyfolder.ui.home

import com.example.studyfolder.data.model.FolderColor
import com.example.studyfolder.data.model.Subject
import com.example.studyfolder.data.model.Task
import java.time.LocalDateTime

/** Satu kartu tugas di Beranda. */
data class TaskItemUi(
    val id: Int,
    val title: String,
    val subjectName: String,
    val color: FolderColor,
    val deadline: LocalDateTime,
    val photoCount: Int,
    val isDone: Boolean,
)

/** Kelompok tugas di Beranda, mis. "Terlambat" atau "Hari ini". */
data class TaskSection(
    val title: String,
    val tasks: List<TaskItemUi>,
)

/** Semua yang ditampilkan layar Beranda. */
data class HomeUiState(
    val userName: String = "Michelle",
    val streakDays: Int = 12,
    val targetDone: Int = 0,
    val targetTotal: Int = 0,
    val sections: List<TaskSection> = emptyList(),
    // ---- tambahan 50% ----
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val unsyncedCount: Int = 0, // tugas belum selesai yang belum masuk kalender HP
    val syncMessage: String? = null,
)

/** Ubah Task (data) jadi TaskItemUi (yang dipakai UI). */
fun Task.toItemUi(subjects: List<Subject>): TaskItemUi {
    val subject = subjects.find { it.id == subjectId }
    return TaskItemUi(
        id = id,
        title = title,
        subjectName = subject?.name ?: "Tanpa folder",
        color = subject?.color ?: FolderColor.Lime,
        deadline = deadline,
        photoCount = photoPaths.size,
        isDone = isDone,
    )
}
