package com.example.studyfolder.ui.notes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Layar Catatan (fitur #14, Michelle).
 * Sudah: daftar catatan berwarna sesuai folder, cari, filter per folder.
 *        Tulis dan ubah catatan di halaman sendiri (NoteEditorScreen), tersimpan di backend.
 * Belum: format tebal/daftar/centang, lampiran foto.
 */
@Composable
fun NotesScreen(
    onOpenNote: (Int) -> Unit,
    onNewNote: (Int) -> Unit, // id folder yang sedang difilter, 0 = semua
    vm: NotesViewModel = viewModel(),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    NotesContent(
        state = state,
        onQueryChange = { vm.setQuery(it) },
        onSelectSubject = { vm.selectSubject(it) },
        onNoteClick = { note -> onOpenNote(note.id) },
        onAddClick = { onNewNote(state.selectedSubjectId ?: 0) },
        onRetry = { vm.load() },
    )
}
