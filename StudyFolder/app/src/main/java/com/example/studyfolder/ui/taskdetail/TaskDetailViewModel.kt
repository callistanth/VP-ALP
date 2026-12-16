package com.example.studyfolder.ui.taskdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyfolder.data.StudyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** ViewModel detail tugas (fitur #6, Callista). */
class TaskDetailViewModel(
    private val repository: StudyRepository = StudyRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskDetailUiState())
    val uiState: StateFlow<TaskDetailUiState> = _uiState.asStateFlow()

    private var taskId: Int? = null

    /**
     * Dipanggil layar dengan id tugas dari route, hanya sekali. Mulai collect lalu ambil versi terbaru.
     */
    fun start(id: Int) {
        if (taskId != null) return
        taskId = id
        viewModelScope.launch { repository.tasks.collect { refresh() } }
        viewModelScope.launch { repository.subjects.collect { refresh() } }
        load()
    }

    /** Ambil versi terbaru tugas ini dari server (mis. foto baru). */
    fun load() {
        val id = taskId ?: return
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            if (repository.subjects.value.isEmpty()) repository.refresh()
            repository.loadTask(id)
                .onSuccess { _uiState.value = _uiState.value.copy(isLoading = false) }
                .onFailure { e -> _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message) }
        }
    }

    /**
     * [UPDATE] Tandai selesai / belum dari halaman detail.
     */
    fun toggleDone() {
        val task = _uiState.value.task ?: return
        viewModelScope.launch {
            repository.setTaskDone(task.id, !task.isDone)
                .onFailure { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
        }
    }

    /**
     * [DELETE] Hapus satu foto tugas.
     */
    fun deletePhoto(photoId: Int) {
        val id = taskId ?: return
        viewModelScope.launch {
            repository.deletePhoto(id, photoId)
                .onFailure { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
        }
    }

    /**
     * [DELETE] Hapus tugas. Berhasil -> isDeleted = true -> layar kembali.
     * Acara kalendernya dihapus oleh TaskDetailScreen sebelum fungsi ini dipanggil.
     */
    fun deleteTask() {
        val id = taskId ?: return
        viewModelScope.launch {
            repository.deleteTask(id)
                .onSuccess { _uiState.value = _uiState.value.copy(isDeleted = true) }
                .onFailure { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
        }
    }

    private fun refresh() {
        val id = taskId ?: return
        val task = repository.tasks.value.find { it.id == id }
        _uiState.value = _uiState.value.copy(
            task = task,
            subject = repository.subjects.value.find { it.id == task?.subjectId },
        )
    }
}
