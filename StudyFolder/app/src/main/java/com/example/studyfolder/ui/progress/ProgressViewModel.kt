package com.example.studyfolder.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyfolder.data.StudyRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** ViewModel layar Progres: streak, XP, level, lencana (fitur #16 sampai #19, Angel). */
class ProgressViewModel(
    private val repository: StudyRepository = StudyRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProgressUiState())
    val uiState: StateFlow<ProgressUiState> = _uiState.asStateFlow()

    init {
        // BELUM DIAJARKAN: collect, sama seperti HomeViewModel
        viewModelScope.launch { repository.tasks.collect { refresh() } }
        viewModelScope.launch { repository.notes.collect { refresh() } }
        viewModelScope.launch { repository.subjects.collect { refresh() } }
        viewModelScope.launch { repository.openDays.collect { refresh() } }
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

    /**
     * Hitung ulang statistik Progres setiap tugas / catatan / folder / hari buka berubah.
     * Semua hitungannya ada di calculateProgress() (ProgressCalculator.kt).
     */
    private fun refresh() {
        _uiState.value = _uiState.value.copy(
            stats = calculateProgress(
                tasks = repository.tasks.value,
                notes = repository.notes.value,
                subjects = repository.subjects.value,
                today = LocalDate.now(),
                openDays = repository.openDays.value,
            ),
        )
    }
}
