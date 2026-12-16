package com.example.studyfolder.ui.folderdetail

import com.example.studyfolder.data.model.Subject
import com.example.studyfolder.data.model.Task

/** Isi folder (fitur #7, Callista). */
data class FolderDetailUiState(
    val subject: Subject? = null,
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isDeleted: Boolean = false, // true setelah folder dihapus, layar lalu kembali
) {
    val doneCount: Int
        get() = tasks.count { it.isDone }
}
