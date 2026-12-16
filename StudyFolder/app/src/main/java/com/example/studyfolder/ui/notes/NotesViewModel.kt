package com.example.studyfolder.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyfolder.data.StudyRepository
import com.example.studyfolder.ui.components.formatIndo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** ViewModel layar Catatan (fitur #14, Michelle). */
class NotesViewModel(
    private val repository: StudyRepository = StudyRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotesUiState())
    val uiState: StateFlow<NotesUiState> = _uiState.asStateFlow()

    init {
        // BELUM DIAJARKAN: collect, sama seperti FolderViewModel
        viewModelScope.launch { repository.notes.collect { refresh() } }
        viewModelScope.launch { repository.subjects.collect { refresh() } }
        load()
    }

    fun load() {
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            repository.refresh()
                .onSuccess { _uiState.value = _uiState.value.copy(isLoading = false) }
                .onFailure { e -> _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message) }
        }
    }

    /** Filter per folder. null = semua. */
    fun selectSubject(id: Int?) {
        _uiState.value = _uiState.value.copy(selectedSubjectId = id)
        refresh()
    }

    fun setQuery(text: String) {
        _uiState.value = _uiState.value.copy(query = text)
        refresh()
    }

    /** Simpan catatan baru (id = null) atau ubah catatan lama. */
    fun save(id: Int?, subjectId: Int, title: String, content: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val result = if (id == null) {
                repository.addNote(subjectId, title, content)
            } else {
                repository.updateNote(id, subjectId, title, content)
            }
            result.onFailure { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            repository.deleteNote(id)
                .onFailure { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
        }
    }

    private fun refresh() {
        val state = _uiState.value
        val subjects = repository.subjects.value
        val query = state.query.trim().lowercase()
        val notes = repository.notes.value
            .filter { state.selectedSubjectId == null || it.subjectId == state.selectedSubjectId }
            .filter { query.isEmpty() || it.title.lowercase().contains(query) || it.content.lowercase().contains(query) }
            .map { it.toItemUi(subjects, formatIndo(it.updatedAt, "d MMM, HH:mm")) }
        _uiState.value = state.copy(notes = notes, subjects = subjects)
    }
}
