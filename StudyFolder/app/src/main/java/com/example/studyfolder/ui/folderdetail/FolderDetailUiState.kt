package com.example.studyfolder.ui.folderdetail

import com.example.studyfolder.data.model.Member
import com.example.studyfolder.data.model.FolderPhoto
import com.example.studyfolder.data.model.Note
import com.example.studyfolder.data.model.Subject
import com.example.studyfolder.data.model.Task

/** Tab di isi folder. */
enum class FolderTab(val label: String) { Tasks("Tugas"), Notes("Catatan"), Photos("Foto") }

/** Isi folder (fitur #7, Callista): tugas, catatan, dan foto dalam satu mata kuliah. */
data class FolderDetailUiState(
    val subject: Subject? = null,
    val tasks: List<Task> = emptyList(),
    val notes: List<Note> = emptyList(),
    val photos: List<FolderPhoto> = emptyList(),
    val selectedTab: FolderTab = FolderTab.Tasks,
    val isPhotosLoading: Boolean = false,
    val members: List<Member> = emptyList(), // bagikan folder
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isDeleted: Boolean = false, // true setelah folder dihapus, layar lalu kembali
) {
    val doneCount: Int
        get() = tasks.count { it.isDone }
}
