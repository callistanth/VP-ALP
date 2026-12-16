package com.example.studyfolder.ui.notes

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Halaman tulis / ubah catatan (fitur #14, Michelle). Dibuka dari layar Catatan.
 * noteId 0 = catatan baru. subjectId = folder yang langsung terpilih (0 = folder pertama).
 * Bisa juga dibuka dari kamera ("Catatan"): foto kamera jadi lampiran catatan.
 */
@Composable
fun NoteEditorScreen(
    noteId: Int,
    subjectId: Int,
    onBack: () -> Unit,
    initialPhotos: List<String> = emptyList(), // foto dari kamera
    onFinished: () -> Unit = onBack, // dipanggil setelah disimpan / dihapus
    vm: NoteEditorViewModel = viewModel(),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    // BELUM DIAJARKAN: LaunchedEffect, sama seperti Detail tugas milik Callista
    LaunchedEffect(noteId) { vm.start(noteId, subjectId, initialPhotos) }
    LaunchedEffect(state.isFinished) { if (state.isFinished) onFinished() }

    var showDeleteConfirm by remember { mutableStateOf(false) }

    NoteEditorContent(
        state = state,
        onBack = onBack,
        onDelete = { showDeleteConfirm = true },
        onSubjectChange = { vm.setSubject(it) },
        onTitleChange = { vm.setTitle(it) },
        onContentChange = { vm.setContent(it) },
        onSave = { vm.save() },
    )

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus catatan?") },
            text = { Text("Catatan \"${state.title}\" akan dihapus.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    vm.delete()
                }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Batal") }
            },
        )
    }
}
