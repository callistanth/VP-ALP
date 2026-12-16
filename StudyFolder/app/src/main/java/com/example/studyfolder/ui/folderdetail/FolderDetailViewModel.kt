package com.example.studyfolder.ui.folderdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyfolder.data.StudyRepository
import com.example.studyfolder.data.model.FolderColor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** ViewModel isi folder (fitur #7, Callista). */
class FolderDetailViewModel(
    private val repository: StudyRepository = StudyRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FolderDetailUiState())
    val uiState: StateFlow<FolderDetailUiState> = _uiState.asStateFlow()

    private var subjectId: Int? = null

    /** Dipanggil layar dengan id dari route. Hanya jalan sekali. */
    fun start(id: Int) {
        if (subjectId != null) return
        subjectId = id
        viewModelScope.launch { repository.subjects.collect { refresh() } }
        viewModelScope.launch { repository.tasks.collect { refresh() } }
        if (repository.subjects.value.none { it.id == id }) load()
    }

    fun load() {
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            repository.refresh()
                .onSuccess { _uiState.value = _uiState.value.copy(isLoading = false) }
                .onFailure { e -> _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message) }
        }
    }

    fun rename(newName: String, newColor: FolderColor) {
        val id = subjectId ?: return
        if (newName.isBlank()) return
        viewModelScope.launch {
            repository.renameSubject(id, newName, newColor)
                .onFailure { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
        }
    }

    fun delete() {
        val id = subjectId ?: return
        viewModelScope.launch {
            repository.deleteSubject(id)
                .onSuccess { _uiState.value = _uiState.value.copy(isDeleted = true) }
                .onFailure { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
        }
    }

    fun toggleDone(taskId: Int) {
        val task = repository.tasks.value.find { it.id == taskId } ?: return
        viewModelScope.launch {
            repository.setTaskDone(taskId, !task.isDone)
                .onFailure { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
        }
    }

    private fun refresh() {
        val id = subjectId ?: return
        _uiState.value = _uiState.value.copy(
            subject = repository.subjects.value.find { it.id == id },
            tasks = repository.tasks.value.filter { it.subjectId == id }.sortedBy { it.deadline },
        )
    }
}
