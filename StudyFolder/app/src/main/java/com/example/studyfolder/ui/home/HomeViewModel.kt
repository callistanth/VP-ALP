package com.example.studyfolder.ui.home

import com.example.studyfolder.data.AuthRepository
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
        viewModelScope.launch { repository.openDays.collect { refresh() } }
        // Membuka aplikasi = hari aktif untuk streak
        viewModelScope.launch { repository.markOpenedToday() }
        load()
    }

    /**
     * [READ] Ambil ulang data dari server (dipanggil saat Beranda dibuka dan tombol "Coba lagi").
     */
    fun load() {
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            repository.refresh()
                .onSuccess { _uiState.value = _uiState.value.copy(isLoading = false) }
                .onFailure { e -> _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message) }
        }
    }

    /**
     * [UPDATE] Checklist deadline: status dibalik (selesai <-> belum) lalu dikirim ke server.
     * Backend mengisi doneAt untuk streak dan XP. Tampilan ikut berubah lewat collect.
     */
    fun toggleDone(taskId: Int) {
        val task = repository.tasks.value.find { it.id == taskId } ?: return
        viewModelScope.launch {
            repository.setTaskDone(taskId, !task.isDone)
                .onFailure { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
        }
    }

    /**
     * Pengingat lewat kalender HP (fitur #4, Angel). Dipanggil setelah izin kalender diberikan.
     * 1. Cari tugas belum selesai yang belum punya calendarEventId.
     * 2. Tulis tiap tugas ke kalender HP lewat DeviceCalendarSync.addDeadline().
     * 3. Simpan id acaranya ke server supaya tidak dobel.
     * 4. Tampilkan pesan hasilnya.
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

    /**
     * Bangun ulang isi Beranda: target hari ini (tugas yang deadline-nya hari ini), kelompok deadline
     * (Terlambat, Hari ini, Minggu ini, Nanti, Selesai), jumlah tugas belum sinkron, nama user, dan streak dari calculateProgress().
     */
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
            userName = AuthRepository.userName.ifBlank { "teman" }, // nama dari akun yang login
            // Streak asli dari layar Progres (bukan angka contoh lagi)
            streakDays = calculateProgress(
                tasks, repository.notes.value, repository.subjects.value, now.toLocalDate(), repository.openDays.value,
            ).streak,
        )
    }
}
