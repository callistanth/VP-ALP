package com.example.studyfolder.ui.taskdetail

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
 * Detail tugas (fitur #6, Callista).
 * 50%: judul, folder, deadline, catatan, foto dari server, hapus foto, tandai selesai, hapus tugas
 *      (Angel nanti menambah: acara di kalender HP ikut dihapus).
 * Belum: edit judul/deadline, lihat foto layar penuh.
 */
@Composable
fun TaskDetailScreen(
    taskId: Int,
    onBack: () -> Unit,
    vm: TaskDetailViewModel = viewModel(),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(taskId) { vm.start(taskId) }
    LaunchedEffect(state.isDeleted) { if (state.isDeleted) onBack() }

    var showDeleteConfirm by remember { mutableStateOf(false) }

    TaskDetailContent(
        state = state,
        onBack = onBack,
        onDeleteTask = { showDeleteConfirm = true },
        onDeletePhoto = { photoId -> vm.deletePhoto(photoId) },
        onToggleDone = { vm.toggleDone() },
        onRetry = { vm.load() },
    )

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus tugas?") },
            text = { Text("Tugas dan semua fotonya akan dihapus.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    // Angel menambah: hapus juga acara di kalender HP (tahap 50% Angel)
                    vm.deleteTask()
                }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Batal") }
            },
        )
    }
}
