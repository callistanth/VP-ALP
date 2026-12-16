package com.example.studyfolder.ui.newtask

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyfolder.data.DeviceCalendarSync
import com.example.studyfolder.data.PhotoStorage
import com.example.studyfolder.data.StudyRepository
import com.example.studyfolder.data.model.Task
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel untuk alur tambah tugas (Kamera -> Tugas baru, fitur #2 dan #3, Michelle).
 * Dipakai bersama oleh dua layar supaya foto dari Kamera terbawa ke form.
 * 50%: folder dari StudyRepository, catatan, hapus foto, impor galeri,
 *      simpan ke backend + upload foto, lalu masuk kalender HP kalau dipilih.
 */
class AddTaskViewModel(
    private val repository: StudyRepository = StudyRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NewTaskUiState())
    val uiState: StateFlow<NewTaskUiState> = _uiState.asStateFlow()

    init {
        // Folder ikut berubah kalau ada folder baru dari layar Folder
        viewModelScope.launch {
            repository.subjects.collect { all ->
                val subjects = all.filter { it.canWrite } // folder "Bisa lihat" tidak bisa ditambah tugas
                val selected = _uiState.value.selectedSubjectId ?: subjects.firstOrNull()?.id
                _uiState.value = _uiState.value.copy(subjects = subjects, selectedSubjectId = selected)
            }
        }
        if (repository.subjects.value.isEmpty()) {
            viewModelScope.launch {
                repository.refresh().onFailure { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
            }
        }
    }

    fun addPhoto(path: String) {
        _uiState.value = _uiState.value.copy(photoPaths = _uiState.value.photoPaths + path)
    }

    /** 50%: hapus satu foto dari form (file-nya juga dihapus). */
    fun removePhoto(path: String) {
        PhotoStorage.delete(listOf(path))
        _uiState.value = _uiState.value.copy(photoPaths = _uiState.value.photoPaths - path)
    }

    fun selectSubject(id: Int) {
        _uiState.value = _uiState.value.copy(selectedSubjectId = id, errorMessage = null)
    }

    /** Ganti ke folder berikutnya (dipakai tombol folder di layar Kamera). */
    fun selectNextSubject() {
        val subjects = _uiState.value.subjects
        if (subjects.isEmpty()) return
        val index = subjects.indexOfFirst { it.id == _uiState.value.selectedSubjectId }
        val next = subjects[(index + 1) % subjects.size]
        selectSubject(next.id)
    }

    fun setTitle(title: String) {
        _uiState.value = _uiState.value.copy(title = title, errorMessage = null)
    }

    fun setNote(note: String) {
        _uiState.value = _uiState.value.copy(note = note)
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

    /**
     * [CREATE] Simpan tugas baru (langkah terakhir form Tugas baru).
     * 1. validate(): folder, judul, panjang teks, dan deadline harus setelah waktu sekarang.
     * 2. Buat Task dengan id 0 (id asli dibuat backend).
     * 3. repository.addTask() -> POST /tasks + upload foto.
     * 4. Kalau "Tambah ke kalender" aktif dan [calendar] tidak null (izin sudah diberikan):
     *    tulis ke kalender HP lalu simpan id acaranya.
     * 5. Hapus salinan foto lokal, kosongkan form, lalu onSaved(id tugas baru).
     * Catatan: remindMe belum dipakai karena notifikasi pengingat belum dibuat.
     */
    fun save(calendar: DeviceCalendarSync?, onSaved: (Int) -> Unit) {
        val state = _uiState.value
        val error = validate(state, LocalDateTime.now())
        if (error != null) {
            _uiState.value = state.copy(errorMessage = error)
            return
        }
        _uiState.value = state.copy(isSaving = true, errorMessage = null)
        viewModelScope.launch {
            val draft = Task(
                id = 0, // id dibuat backend
                subjectId = state.selectedSubjectId!!,
                title = state.title,
                deadline = state.deadline,
                note = state.note.ifBlank { null },
            )
            repository.addTask(draft, state.photoPaths.map { File(it) })
                .onSuccess { saved ->
                    if (state.addToCalendar && calendar != null) {
                        val subjectName = state.subjects.find { it.id == saved.subjectId }?.name ?: "Tugas"
                        val eventId = calendar.addDeadline(saved.title, subjectName, saved.deadline)
                        if (eventId != null) repository.setCalendarEventId(saved.id, eventId)
                    }
                    // Foto sudah ada di server, salinan lokal tidak perlu lagi
                    PhotoStorage.delete(state.photoPaths)
                    _uiState.value = NewTaskUiState(
                        subjects = state.subjects,
                        selectedSubjectId = state.selectedSubjectId,
                    )
                    onSaved(saved.id)
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(isSaving = false, errorMessage = e.message)
                }
        }
    }

    /**
     * "Foto saja": simpan semua foto langsung ke folder yang dipilih, tanpa tugas atau catatan.
     * Kalau berhasil, [onSaved] dipanggil dengan id folder.
     */
    fun savePhotosOnly(onSaved: (Int) -> Unit) {
        val state = _uiState.value
        val subjectId = state.selectedSubjectId
        if (subjectId == null) {
            _uiState.value = state.copy(errorMessage = "Pilih folder dulu")
            return
        }
        if (state.photoPaths.isEmpty()) {
            _uiState.value = state.copy(errorMessage = "Belum ada foto. Kembali ke kamera untuk memotret.")
            return
        }
        _uiState.value = state.copy(isSaving = true, errorMessage = null)
        viewModelScope.launch {
            repository.savePhotosToFolder(subjectId, state.photoPaths.map { File(it) })
                .onSuccess {
                    discard() // foto sudah di server, salinan lokal dihapus
                    onSaved(subjectId)
                }
                .onFailure { e -> _uiState.value = _uiState.value.copy(isSaving = false, errorMessage = e.message) }
        }
    }

    /** Batal: hapus foto yang sudah diambil dan kosongkan form. */
    fun discard() {
        PhotoStorage.delete(_uiState.value.photoPaths)
        _uiState.value = NewTaskUiState(
            subjects = _uiState.value.subjects,
            selectedSubjectId = _uiState.value.subjects.firstOrNull()?.id,
        )
    }
}

/** Cek isi form. Mengembalikan pesan error, atau null kalau sudah benar. */
fun validate(state: NewTaskUiState, now: LocalDateTime): String? {
    return when {
        state.selectedSubjectId == null -> "Pilih folder mata kuliah dulu"
        state.title.isBlank() -> "Judul tugas belum diisi"
        state.title.length > 80 -> "Judul maksimal 80 karakter"
        state.note.length > 500 -> "Catatan maksimal 500 karakter"
        !state.deadline.isAfter(now) -> "Deadline harus setelah waktu sekarang"
        else -> null
    }
}
