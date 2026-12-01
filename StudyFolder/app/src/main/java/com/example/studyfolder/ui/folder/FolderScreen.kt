package com.example.studyfolder.ui.folder

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studyfolder.data.model.FolderColor
import com.example.studyfolder.viewmodel.FolderViewModel

/**
 * Layar Folder (fitur #1, Callista).
 * Sudah: daftar folder dari StudyRepository, jumlah tugas & foto, progres, tambah folder.
 * Belum: ganti nama, hapus, buka isi folder (#7), detail tugas (#6).
 */
@Composable
fun FolderScreen(vm: FolderViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    // State dialog cukup disimpan di UI, karena hanya soal tampilan
    var showDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newColor by remember { mutableStateOf(FolderColor.Lime) }

    FolderContent(
        state = state,
        onFolderClick = { /* TODO (Callista): buka isi folder */ },
        onAddFolderClick = { showDialog = true },
    )

    if (showDialog) {
        AddFolderDialog(
            name = newName,
            selectedColor = newColor,
            onNameChange = { newName = it },
            onColorChange = { newColor = it },
            onConfirm = {
                vm.addFolder(newName, newColor)
                newName = ""
                newColor = FolderColor.Lime
                showDialog = false
            },
            onDismiss = { showDialog = false },
        )
    }
}