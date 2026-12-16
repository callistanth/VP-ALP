package com.example.studyfolder.ui.notes

import java.io.File
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyfolder.data.StudyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** ViewModel halaman tulis / ubah catatan (fitur #14, Michelle). */
class NoteEditorViewModel(
    private val repository: StudyRepository = StudyRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NoteEditorUiState())
    val uiState: StateFlow<NoteEditorUiState> = _uiState.asStateFlow()

    private var noteId: Int? = null
    private var started = false

    /**
     * Isi form saat halaman dibuka (hanya sekali, walau layar di-recompose).
     * - noteId dari route ada di daftar -> mode UBAH, form diisi data lama.
     * - noteId 0 -> catatan BARU, folder = folder yang dioper dari route atau folder pertama.
     * Hanya folder canWrite yang bisa dipilih (folder "Bisa lihat" tidak bisa ditambah catatan).
     * initialPhotos = foto dari kamera kalau catatan dibuat lewat tombol kamera.
     */
    fun start(id: Int, subjectId: Int, initialPhotos: List<String> = emptyList()) {
        if (started) return
        started = true
        val existing = repository.notes.value.find { it.id == id }
        noteId = existing?.id
        val subjects = repository.subjects.value.filter { it.canWrite } // folder "Bisa lihat" tidak bisa ditambah catatan
        _uiState.value = if (existing != null) {
            NoteEditorUiState(
                subjects = subjects,
                subjectId = existing.subjectId,
                title = existing.title,
                content = existing.content,
                photoPaths = existing.photoPaths,
                isNew = false,
            )
        } else {
            NoteEditorUiState(
                subjects = subjects,
                subjectId = if (subjectId != 0) subjectId else subjects.firstOrNull()?.id,
                photoPaths = initialPhotos,
            )
        }
        // Folder baru dari layar Folder ikut muncul
        viewModelScope.launch {
            repository.subjects.collect { list -> _uiState.value = _uiState.value.copy(subjects = list.filter { it.canWrite }) }
        }
    }

    fun setSubject(id: Int) {
        _uiState.value = _uiState.value.copy(subjectId = id)
    }

    fun setTitle(text: String) {
        _uiState.value = _uiState.value.copy(title = text, errorMessage = null)
    }

    fun setContent(text: String) {
        _uiState.value = _uiState.value.copy(content = text)
    }

    /**
     * [CREATE / UPDATE] Tombol Simpan catatan.
     * 1. Validasi: folder dan judul wajib diisi.
     * 2. noteId null -> addNote() (CREATE, ikut upload foto). noteId ada -> updateNote() (UPDATE).
     * 3. Berhasil: isFinished = true -> NoteEditorScreen kembali ke halaman sebelumnya.
     */
    fun save() {
        val state = _uiState.value
        val subjectId = state.subjectId
        if (subjectId == null || state.title.isBlank()) {
            _uiState.value = state.copy(errorMessage = "Pilih folder dan isi judul dulu")
            return
        }
        _uiState.value = state.copy(isSaving = true, errorMessage = null)
        viewModelScope.launch {
            val id = noteId
            val result = if (id == null) {
                repository.addNote(subjectId, state.title, state.content, state.photoPaths.map { File(it) })
            } else {
                repository.updateNote(id, subjectId, state.title, state.content)
            }
            result
                .onSuccess { _uiState.value = _uiState.value.copy(isSaving = false, isFinished = true) }
                .onFailure { e -> _uiState.value = _uiState.value.copy(isSaving = false, errorMessage = e.message) }
        }
    }

    /**
     * [DELETE] Hanya untuk catatan lama. Berhasil -> isFinished = true -> halaman ditutup.
     */
    fun delete() {
        val id = noteId ?: return
        viewModelScope.launch {
            repository.deleteNote(id)
                .onSuccess { _uiState.value = _uiState.value.copy(isFinished = true) }
                .onFailure { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
        }
    }
}
