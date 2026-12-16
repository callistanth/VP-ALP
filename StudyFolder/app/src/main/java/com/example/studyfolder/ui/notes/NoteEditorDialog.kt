package com.example.studyfolder.ui.notes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.studyfolder.data.model.Subject
import com.example.studyfolder.ui.components.SelectChip
import com.example.studyfolder.ui.components.toColor
import com.example.studyfolder.ui.theme.Cherry

/**
 * Dialog tulis / ubah catatan (stateless).
 * BELUM DIAJARKAN: AlertDialog, sama seperti dialog folder milik Callista.
 */
@Composable
fun NoteEditorDialog(
    isNew: Boolean,
    subjects: List<Subject>,
    subjectId: Int?,
    title: String,
    content: String,
    onSubjectChange: (Int) -> Unit,
    onTitleChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Catatan baru" else "Ubah catatan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Folder", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(subjects) { subject ->
                        SelectChip(subject.name, subject.id == subjectId, subject.color.toColor()) {
                            onSubjectChange(subject.id)
                        }
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Judul") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = onContentChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Isi catatan") },
                    minLines = 5,
                    maxLines = 10,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onSave, enabled = title.isNotBlank() && subjectId != null) { Text("Simpan") }
        },
        dismissButton = {
            if (isNew) {
                TextButton(onClick = onDismiss) { Text("Batal") }
            } else {
                TextButton(onClick = onDelete) { Text("Hapus", color = Cherry) }
            }
        },
    )
}
