package com.example.studyfolder.ui.folder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyfolder.data.StudyRepository
import com.example.studyfolder.data.model.FolderColor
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
        // BELUM DIAJARKAN: collect = jalankan kode setiap kali isi StateFlow berubah.
        // Jadi kartu folder langsung ikut berubah saat folder atau tugas ditambah.
        viewModelScope.launch {
            repository.subjects.collect { refresh() }
        }
        viewModelScope.launch {
            repository.tasks.collect { refresh() }
        }
        load()
    }

    /** 50%: ambil data dari server. Dipanggil saat layar dibuka dan tombol "Coba lagi". */
    fun load() {
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            repository.refresh()
                .onSuccess { _uiState.value = _uiState.value.copy(isLoading = false) }
                .onFailure { e -> _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message) }
        }
    }

    fun addFolder(name: String, color: FolderColor) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addSubject(name, color)
                .onFailure { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
        }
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
