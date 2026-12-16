package com.example.studyfolder.ui.newtask

import androidx.lifecycle.ViewModel
import com.example.studyfolder.data.PhotoStorage
import com.example.studyfolder.data.SampleData
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel untuk alur tambah tugas (Kamera -> Tugas baru, fitur #2 dan #3, Michelle).
 * Dipakai bersama oleh dua layar supaya foto dari Kamera terbawa ke form.
 */
class AddTaskViewModel : ViewModel() {

    // Sementara folder diambil dari SampleData.
    // Setelah branch callista digabung, ganti dengan StudyRepository.subjects.value
    private val subjects = SampleData.subjects

    private val _uiState = MutableStateFlow(
        NewTaskUiState(subjects = subjects, selectedSubjectId = subjects.first().id),
    )
    val uiState: StateFlow<NewTaskUiState> = _uiState.asStateFlow()

    fun addPhoto(path: String) {
        _uiState.value = _uiState.value.copy(photoPaths = _uiState.value.photoPaths + path)
    }

    fun selectSubject(id: Int) {
        _uiState.value = _uiState.value.copy(selectedSubjectId = id, errorMessage = null)
    }

    /** Ganti ke folder berikutnya (sementara, sebelum ada pilihan folder yang lebih bagus). */
    fun selectNextSubject() {
        val index = subjects.indexOfFirst { it.id == _uiState.value.selectedSubjectId }
        val next = subjects[(index + 1) % subjects.size]
        selectSubject(next.id)
    }

    fun setTitle(title: String) {
        _uiState.value = _uiState.value.copy(title = title, errorMessage = null)
    }

    fun setDeadlineDate(date: LocalDate) {
        val time = _uiState.value.deadline.toLocalTime()
        _uiState.value = _uiState.value.copy(deadline = LocalDateTime.of(date, time), errorMessage = null)
    }

    fun setDeadlineTime(time: LocalTime) {
        val date = _uiState.value.deadline.toLocalDate()
        _uiState.value = _uiState.value.copy(deadline = LocalDateTime.of(date, time), errorMessage = null)
    }

    fun setAddToCalendar(checked: Boolean) {
        _uiState.value = _uiState.value.copy(addToCalendar = checked)
    }

    fun setRemindMe(checked: Boolean) {
        _uiState.value = _uiState.value.copy(remindMe = checked)
    }

    /** Simpan tugas. Mengembalikan true kalau berhasil, false kalau isian belum benar. */
    fun save(): Boolean {
        val error = validate(_uiState.value, LocalDateTime.now())
        if (error != null) {
            _uiState.value = _uiState.value.copy(errorMessage = error)
            return false
        }
        // TODO(Michelle): setelah branch callista digabung, simpan ke StudyRepository.addTask(...)
        // TODO(Michelle): kalau addToCalendar aktif, panggil DeviceCalendarSync milik Angel
        return true
    }

    /** Batal: hapus foto yang sudah diambil dan kosongkan form. */
    fun discard() {
        PhotoStorage.delete(_uiState.value.photoPaths)
        _uiState.value = NewTaskUiState(subjects = subjects, selectedSubjectId = subjects.first().id)
    }
}

/** Cek isi form. Mengembalikan pesan error, atau null kalau sudah benar. */
fun validate(state: NewTaskUiState, now: LocalDateTime): String? {
    return when {
        state.selectedSubjectId == null -> "Pilih folder mata kuliah dulu"
        state.title.isBlank() -> "Judul tugas belum diisi"
        state.title.length > 80 -> "Judul maksimal 80 karakter"
        !state.deadline.isAfter(now) -> "Deadline harus setelah waktu sekarang"
        else -> null
    }
}
