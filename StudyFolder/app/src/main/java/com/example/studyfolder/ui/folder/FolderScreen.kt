package com.example.studyfolder.ui.folder

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studyfolder.data.model.FolderColor

/**
 * Layar Folder (fitur #1, Callista).
 * 20%: daftar folder, jumlah tugas & foto, progres, tambah folder.
 * 50%: data dari backend, loading & error, buka isi folder (#7).
 */
@Composable
fun FolderScreen(
    onFolderClick: (Int) -> Unit,
    vm: FolderViewModel = viewModel(),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    // State dialog cukup disimpan di UI, karena hanya soal tampilan
    var showDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newColor by remember { mutableStateOf(FolderColor.Lavender) }

    FolderContent(
        state = state,
        onFolderClick = onFolderClick,
        onAddFolderClick = { showDialog = true },
        onRetry = { vm.load() },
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
                newColor = FolderColor.Lavender
                showDialog = false
            },
            onDismiss = { showDialog = false },
        )
    }
}
