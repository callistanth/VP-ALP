package com.example.studyfolder.ui.folderdetail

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
import com.example.studyfolder.data.model.FolderColor
import com.example.studyfolder.ui.folder.AddFolderDialog
import java.time.LocalDateTime

/**
 * Isi folder (fitur #7, Callista).
 * 50%: daftar tugas di folder, centang selesai, ubah nama/warna, hapus folder.
 * Belum: urutkan/filter tugas, cari.
 */
@Composable
fun FolderDetailScreen(
    subjectId: Int,
    onBack: () -> Unit,
    onTaskClick: (Int) -> Unit,
    vm: FolderDetailViewModel = viewModel(),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val now = remember { LocalDateTime.now() }

    // BELUM DIAJARKAN: LaunchedEffect = jalankan kode sekali saat layar tampil (atau saat key berubah)
    LaunchedEffect(subjectId) { vm.start(subjectId) }
    LaunchedEffect(state.isDeleted) { if (state.isDeleted) onBack() }

    var showEdit by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf("") }
    var editColor by remember { mutableStateOf(FolderColor.Lime) }

    FolderDetailContent(
        state = state,
        now = now,
        onBack = onBack,
        onEdit = {
            editName = state.subject?.name ?: ""
            editColor = state.subject?.color ?: FolderColor.Lime
            showEdit = true
        },
        onDelete = { showDeleteConfirm = true },
        onRetry = { vm.load() },
        onTaskClick = onTaskClick,
        onToggleDone = { id -> vm.toggleDone(id) },
    )

    if (showEdit) {
        AddFolderDialog(
            name = editName,
            selectedColor = editColor,
            onNameChange = { editName = it },
            onColorChange = { editColor = it },
            onConfirm = {
                vm.rename(editName, editColor)
                showEdit = false
            },
            onDismiss = { showEdit = false },
            title = "Ubah folder",
        )
    }

    if (showDeleteConfirm) {
        // BELUM DIAJARKAN: AlertDialog
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus folder?") },
            text = { Text("Semua tugas dan foto di folder \"${state.subject?.name}\" ikut terhapus.") },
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
