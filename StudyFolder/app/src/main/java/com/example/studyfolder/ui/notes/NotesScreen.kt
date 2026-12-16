package com.example.studyfolder.ui.notes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Layar Catatan (fitur #14, Michelle).
 * Sudah: daftar catatan berwarna sesuai folder, cari, filter per folder, tulis, ubah, hapus (tersimpan di backend).
 * Belum: format tebal/daftar/centang, lampiran foto.
 */
@Composable
fun NotesScreen(vm: NotesViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    // State dialog cukup di UI (seperti dialog folder)
    var showEditor by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<Int?>(null) }
    var subjectId by remember { mutableStateOf<Int?>(null) }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    NotesContent(
        state = state,
        onQueryChange = { vm.setQuery(it) },
        onSelectSubject = { vm.selectSubject(it) },
        onNoteClick = { note ->
            editingId = note.id
            subjectId = note.subjectId
            title = note.title
            content = note.content
            showEditor = true
        },
        onAddClick = {
            editingId = null
            // Kalau sedang memfilter satu folder, catatan baru otomatis masuk folder itu
            subjectId = state.selectedSubjectId ?: state.subjects.firstOrNull()?.id
            title = ""
            content = ""
            showEditor = true
        },
        onRetry = { vm.load() },
    )

    if (showEditor) {
        NoteEditorDialog(
            isNew = editingId == null,
            subjects = state.subjects,
            subjectId = subjectId,
            title = title,
            content = content,
            onSubjectChange = { subjectId = it },
            onTitleChange = { title = it },
            onContentChange = { content = it },
            onSave = {
                val folder = subjectId
                if (folder != null) vm.save(editingId, folder, title, content)
                showEditor = false
            },
            onDelete = {
                editingId?.let { vm.delete(it) }
                showEditor = false
            },
            onDismiss = { showEditor = false },
        )
    }
}
