package com.example.studyfolder.ui.folder

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.studyfolder.data.SampleData
import com.example.studyfolder.data.model.FolderColor
import java.time.LocalDateTime

@Composable
fun FolderScreen() {
    val now = remember { LocalDateTime.now() }
    var showDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newColor by remember { mutableStateOf(FolderColor.Lime) }

    FolderContent(
        state = FolderUiState(folders = buildFolderItems(SampleData.subjects, SampleData.tasks(now), now)),
        onFolderClick = {},
        onAddFolderClick = { showDialog = true },
    )

    if (showDialog) {
        AddFolderDialog(
            name = newName,
            selectedColor = newColor,
            onNameChange = { newName = it },
            onColorChange = { newColor = it },
            onConfirm = {
                newName = ""
                showDialog = false
            },
            onDismiss = { showDialog = false },
        )
    }
}