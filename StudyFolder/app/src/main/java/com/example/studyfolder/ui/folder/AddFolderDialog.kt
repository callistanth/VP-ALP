package com.example.studyfolder.ui.folder

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Alignment
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.studyfolder.ui.components.label
import com.example.studyfolder.ui.components.FolderImportanceOrder
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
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
                Text("Seberapa penting?", style = MaterialTheme.typography.labelLarge)
                // 2 baris x 2 pilihan: Penting, Sedang / Biasa, Santai
                for (rowColors in FolderImportanceOrder.chunked(2)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (color in rowColors) {
                            val selected = color == selectedColor
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(50))
                                    .background(color.toColor())
                                    .border(if (selected) 3.dp else 1.dp, Ink, RoundedCornerShape(50))
                                    .clickable { onColorChange(color) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = color.label(),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                )
                            }
                        }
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
