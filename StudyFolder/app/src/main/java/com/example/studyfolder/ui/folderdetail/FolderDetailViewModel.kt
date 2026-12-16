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

    /**
     * Dipanggil layar dengan id folder dari route, hanya sekali.
     * tab = tab yang langsung dibuka, mis. Foto setelah "Foto saja" dari kamera.
     * Mulai collect subjects / tasks / notes supaya isi folder selalu terbaru, lalu ambil foto.
     */
    fun start(id: Int, tab: FolderTab = FolderTab.Tasks) {
        if (subjectId != null) return
        subjectId = id
        _uiState.value = _uiState.value.copy(selectedTab = tab)
        viewModelScope.launch { repository.subjects.collect { refresh() } }
        viewModelScope.launch { repository.tasks.collect { refresh() } }
        viewModelScope.launch { repository.notes.collect { refresh() } }
        if (repository.subjects.value.none { it.id == id }) load()
        loadPhotos()
    }

    fun selectTab(tab: FolderTab) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
        if (tab == FolderTab.Photos) loadPhotos() // ambil ulang, siapa tahu ada foto baru
    }

    /**
     * [READ] Foto diambil langsung dari server: foto saja + foto tugas + foto catatan di folder ini.
     */
    fun loadPhotos() {
        val id = subjectId ?: return
        _uiState.value = _uiState.value.copy(isPhotosLoading = true)
        viewModelScope.launch {
            repository.getFolderPhotos(id)
                .onSuccess { list -> _uiState.value = _uiState.value.copy(photos = list, isPhotosLoading = false) }
                .onFailure { e -> _uiState.value = _uiState.value.copy(isPhotosLoading = false, errorMessage = e.message) }
        }
    }

    // ---------- Bagikan folder (fitur #15) ----------

    /**
     * [READ] Daftar anggota untuk dialog Bagikan.
     */
    fun loadMembers() {
        val id = subjectId ?: return
        viewModelScope.launch {
            repository.getMembers(id)
                .onSuccess { list -> _uiState.value = _uiState.value.copy(members = list) }
                .onFailure { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
        }
    }

    /**
     * [UPDATE] Pemilik membuat kode undangan. role: "viewer" (Bisa lihat) atau "editor" (Bisa menambah).
     * Folder di state ikut terbarui lewat collect, jadi kodenya langsung tampil di dialog.
     */
    fun createInvite(role: String) {
        val id = subjectId ?: return
        viewModelScope.launch {
            repository.createInvite(id, role).onFailure { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
        }
    }

    /**
     * [UPDATE] Matikan kode undangan.
     */
    fun removeInvite() {
        val id = subjectId ?: return
        viewModelScope.launch {
            repository.removeInvite(id).onFailure { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
        }
    }

    /**
     * [DELETE] Keluar dari folder teman. Berhasil -> isDeleted = true -> layar kembali.
     */
    fun leave() {
        val id = subjectId ?: return
        viewModelScope.launch {
            repository.leaveFolder(id)
                .onSuccess { _uiState.value = _uiState.value.copy(isDeleted = true) }
                .onFailure { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
        }
    }

    /**
     * [DELETE] Hapus foto di tab Foto, lalu muat ulang grid foto.
     */
    fun deletePhoto(photoId: Int) {
        viewModelScope.launch {
            repository.deleteFolderPhoto(photoId)
                .onSuccess { loadPhotos() }
                .onFailure { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
        }
    }

    /**
     * [READ] Ambil ulang data dari server (dipakai kalau folder belum ada di memori).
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
     * [UPDATE] Ubah nama / warna folder (hanya pemilik; tombolnya disembunyikan untuk anggota lain).
     */
    fun rename(newName: String, newColor: FolderColor) {
        val id = subjectId ?: return
        if (newName.isBlank()) return
        viewModelScope.launch {
            repository.renameSubject(id, newName, newColor)
                .onFailure { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
        }
    }

    /**
     * [DELETE] Hapus folder beserta isinya. Berhasil -> isDeleted = true -> kembali ke daftar Folder.
     */
    fun delete() {
        val id = subjectId ?: return
        viewModelScope.launch {
            repository.deleteSubject(id)
                .onSuccess { _uiState.value = _uiState.value.copy(isDeleted = true) }
                .onFailure { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
        }
    }

    /**
     * [UPDATE] Checklist tugas di tab Tugas, sama seperti di Beranda.
     */
    fun toggleDone(taskId: Int) {
        val task = repository.tasks.value.find { it.id == taskId } ?: return
        viewModelScope.launch {
            repository.setTaskDone(taskId, !task.isDone)
                .onFailure { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
        }
    }

    /**
     * Ambil folder ini + tugasnya (urut deadline) + catatannya dari StateFlow repository.
     */
    private fun refresh() {
        val id = subjectId ?: return
        _uiState.value = _uiState.value.copy(
            subject = repository.subjects.value.find { it.id == id },
            tasks = repository.tasks.value.filter { it.subjectId == id }.sortedBy { it.deadline },
            notes = repository.notes.value.filter { it.subjectId == id },
        )
    }
}
