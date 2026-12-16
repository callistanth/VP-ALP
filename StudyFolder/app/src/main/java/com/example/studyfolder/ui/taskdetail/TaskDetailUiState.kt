package com.example.studyfolder.ui.taskdetail

import com.example.studyfolder.data.model.Subject
import com.example.studyfolder.data.model.Task

/** Detail tugas (fitur #6, Callista). */
data class TaskDetailUiState(
    val task: Task? = null,
    val subject: Subject? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isDeleted: Boolean = false,
)
