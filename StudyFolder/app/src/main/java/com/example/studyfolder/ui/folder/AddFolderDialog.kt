package com.example.studyfolder.ui.folder

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.studyfolder.data.model.FolderColor
import com.example.studyfolder.ui.components.toColor
import com.example.studyfolder.ui.theme.Ink

/**
 * Dialog "Folder mata kuliah baru" / "Ubah folder" (stateless).
 * BELUM DIAJARKAN: AlertDialog (cara pakainya mirip Card: isi diberikan lewat parameter).
 */
@Composable
fun AddFolderDialog(
    name: String,
    selectedColor: FolderColor,
    onNameChange: (String) -> Unit,
    onColorChange: (FolderColor) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    title: String = "Folder mata kuliah baru", // 50%: dipakai juga untuk dialog ganti nama
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = { Text("Nama mata kuliah") },
                    singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (color in FolderColor.entries) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(color.toColor())
                                .border(if (color == selectedColor) 3.dp else 1.dp, Ink, CircleShape)
                                .clickable { onColorChange(color) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = name.isNotBlank()) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
    )
}
