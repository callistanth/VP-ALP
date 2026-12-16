package com.example.studyfolder.ui.folder

import androidx.compose.ui.unit.dp
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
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
    var showJoin by remember { mutableStateOf(false) }
    var joinCode by remember { mutableStateOf("") }
    var joinMessage by remember { mutableStateOf<String?>(null) }

    FolderContent(
        state = state,
        onFolderClick = onFolderClick,
        onAddFolderClick = { showDialog = true },
        onRetry = { vm.load() },
        onJoinClick = {
            joinCode = ""
            joinMessage = null
            showJoin = true
        },
    )

    // Gabung pakai kode (fitur #15). BELUM DIAJARKAN: AlertDialog
    if (showJoin) {
        AlertDialog(
            onDismissRequest = { showJoin = false },
            title = { Text("Gabung ke folder teman") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Masukkan kode undangan dari temanmu.")
                    OutlinedTextField(
                        value = joinCode,
                        onValueChange = { joinCode = it.uppercase() },
                        label = { Text("Kode, mis. BASDAT") },
                        singleLine = true,
                    )
                    joinMessage?.let { Text(it, style = MaterialTheme.typography.labelMedium) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.join(joinCode) { message ->
                        joinMessage = message
                        if (message.startsWith("Berhasil")) showJoin = false
                    }
                }, enabled = joinCode.isNotBlank()) { Text("Gabung") }
            },
            dismissButton = {
                TextButton(onClick = { showJoin = false }) { Text("Batal") }
            },
        )
    }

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
