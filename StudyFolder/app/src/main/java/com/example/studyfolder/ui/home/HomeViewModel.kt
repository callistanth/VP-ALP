package com.example.studyfolder.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyfolder.data.DeviceCalendarSync
import com.example.studyfolder.data.StudyRepository
import com.example.studyfolder.ui.progress.calculateProgress
import java.time.LocalDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel Beranda: checklist deadline (fitur #5) dan sinkron kalender (fitur #4), Angel.
 * 20%: tugas dari SampleData.
 * 50%: tugas dari StudyRepository (backend), centang tersimpan ke server, sinkron semua deadline ke kalender HP.
 */
class HomeViewModel(
    private val repository: StudyRepository = StudyRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        // BELUM DIAJARKAN: collect, sama seperti FolderViewModel milik Callista
        viewModelScope.launch { repository.tasks.collect { refresh() } }
        viewModelScope.launch { repository.subjects.collect { refresh() } }
        viewModelScope.launch { repository.notes.collect { refresh() } } // catatan ikut menghitung streak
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

    /** Centang atau batal centang satu tugas, lalu simpan ke server. */
    fun toggleDone(taskId: Int) {
        val task = repository.tasks.value.find { it.id == taskId } ?: return
        viewModelScope.launch {
            repository.setTaskDone(taskId, !task.isDone)
                .onFailure { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
        }
    }

    /**
     * Masukkan semua tugas belum selesai yang belum ada di kalender HP.
     * Dipanggil layar setelah izin kalender diberikan.
     */
    fun syncToCalendar(calendar: DeviceCalendarSync) {
        viewModelScope.launch {
            val targets = repository.tasks.value.filter { !it.isDone && it.calendarEventId == null }
            var added = 0
            for (task in targets) {
                val subjectName = repository.subjects.value.find { it.id == task.subjectId }?.name ?: "Tugas"
                val eventId = calendar.addDeadline(task.title, subjectName, task.deadline)
                if (eventId != null) {
                    repository.setCalendarEventId(task.id, eventId)
                    added++
                }
            }
            val message = when {
                targets.isEmpty() -> "Semua deadline sudah ada di kalender"
                added == 0 -> "Tidak menemukan kalender yang bisa ditulis di HP ini"
                else -> "$added deadline ditambahkan ke kalender"
            }
            _uiState.value = _uiState.value.copy(syncMessage = message)
        }
    }

    fun showSyncMessage(message: String) {
        _uiState.value = _uiState.value.copy(syncMessage = message)
    }

    private fun refresh() {
        val now = LocalDateTime.now()
        val tasks = repository.tasks.value
        val items = tasks.map { it.toItemUi(repository.subjects.value) }
        val dueToday = items.filter { it.deadline.toLocalDate() == now.toLocalDate() }
        _uiState.value = _uiState.value.copy(
            targetDone = dueToday.count { it.isDone },
            targetTotal = dueToday.size,
            sections = groupByDeadline(items, now),
            unsyncedCount = tasks.count { !it.isDone && it.calendarEventId == null },
            // Streak asli dari layar Progres (bukan angka contoh lagi)
            streakDays = calculateProgress(tasks, repository.notes.value, repository.subjects.value, now.toLocalDate()).streak,
        )
    }
}
