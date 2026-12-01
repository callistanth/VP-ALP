package com.example.studyfolder.viewmodel

import com.example.studyfolder.ui.folder.FolderUiState


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyfolder.data.repository.StudyRepository
import com.example.studyfolder.data.model.FolderColor
import com.example.studyfolder.ui.folder.buildFolderItems
import java.time.LocalDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FolderViewModel(
    private val repository: StudyRepository = StudyRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(FolderUiState())
    val uiState: StateFlow<FolderUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.subjects.collect { refresh() }
        }
        viewModelScope.launch {
            repository.tasks.collect { refresh() }
        }
    }

    fun addFolder(name: String, color: FolderColor) {
        if (name.isBlank()) return
        repository.addSubject(name, color)
    }

    private fun refresh() {
        _uiState.value = _uiState.value.copy(
            folders = buildFolderItems(
                subjects = repository.subjects.value,
                tasks = repository.tasks.value,
                now = LocalDateTime.now(),
            ),
        )
    }
}