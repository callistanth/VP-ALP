package com.example.studyfolder.ui.notes

import com.example.studyfolder.ui.theme.Ink
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import java.io.File
import coil3.compose.AsyncImage
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studyfolder.ui.components.PrimaryButton
import com.example.studyfolder.ui.components.RoundIconButton
import com.example.studyfolder.ui.components.SelectChip
import com.example.studyfolder.ui.components.toColor
import com.example.studyfolder.ui.theme.Cherry
import com.example.studyfolder.ui.theme.Muted

/** Isi halaman tulis / ubah catatan (stateless). */
@Composable
fun NoteEditorContent(
    state: NoteEditorUiState,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onSubjectChange: (Int) -> Unit,
    onTitleChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali", onBack)
            Spacer(Modifier.padding(start = 12.dp))
            Text(
                if (state.isNew) "Catatan baru" else "Ubah catatan",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            if (!state.isNew) {
                RoundIconButton(Icons.Rounded.Delete, "Hapus catatan", onDelete, background = Cherry)
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Folder", style = MaterialTheme.typography.labelLarge, color = Muted)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.subjects) { subject ->
                    SelectChip(subject.name, subject.id == state.subjectId, subject.color.toColor()) {
                        onSubjectChange(subject.id)
                    }
                }
            }
            OutlinedTextField(
                value = state.title,
                onValueChange = onTitleChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Judul catatan") },
                textStyle = MaterialTheme.typography.titleLarge,
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
            )
            // Kolom isi mengisi sisa layar seperti kertas catatan
            OutlinedTextField(
                value = state.content,
                onValueChange = onContentChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                placeholder = { Text("Tulis catatanmu di sini...") },
                shape = RoundedCornerShape(16.dp),
            )
            // Foto lampiran (dari kamera atau yang sudah tersimpan)
            if (state.photoPaths.isNotEmpty()) {
                Text("Foto (${state.photoPaths.size})", style = MaterialTheme.typography.labelLarge, color = Muted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.photoPaths) { path ->
                        // BELUM DIAJARKAN: AsyncImage (Coil). URL dari server atau File dari HP
                        AsyncImage(
                            model = if (path.startsWith("http")) path else File(path),
                            contentDescription = "Foto catatan",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(88.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(2.dp, Ink, RoundedCornerShape(14.dp)),
                        )
                    }
                }
            }
            if (state.errorMessage != null) {
                Text(state.errorMessage, color = Cherry, style = MaterialTheme.typography.labelMedium)
            }
        }

        PrimaryButton(
            text = if (state.isSaving) "Menyimpan..." else "Simpan catatan",
            onClick = onSave,
            enabled = state.canSave,
            modifier = Modifier.padding(vertical = 12.dp),
        )
    }
}
