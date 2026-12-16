package com.example.studyfolder.ui.progress

/** Semua yang ditampilkan layar Progres (Angel). */
data class ProgressUiState(
    val stats: ProgressStats = ProgressStats(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
