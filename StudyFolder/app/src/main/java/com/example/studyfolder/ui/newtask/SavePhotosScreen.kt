package com.example.studyfolder.ui.newtask

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.studyfolder.ui.components.PrimaryButton
import com.example.studyfolder.ui.components.RoundIconButton
import com.example.studyfolder.ui.components.SelectChip
import com.example.studyfolder.ui.components.label
import com.example.studyfolder.ui.components.toColor
import com.example.studyfolder.ui.theme.Cherry
import com.example.studyfolder.ui.theme.Ink
import com.example.studyfolder.ui.theme.Muted
import com.example.studyfolder.ui.theme.White
import java.io.File

/**
 * "Foto saja" (Michelle): pilih folder, lalu simpan semua foto dari kamera langsung ke folder itu.
 * Memakai AddTaskViewModel yang sama dengan Kamera supaya fotonya terbawa.
 */
@Composable
fun SavePhotosScreen(
    onBack: () -> Unit,
    onSaved: (Int) -> Unit,
    vm: AddTaskViewModel = viewModel(),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()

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
            RoundIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali ke kamera", onBack)
            Spacer(Modifier.width(12.dp))
            Text("Simpan foto ke folder", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Foto (${state.photoPaths.size})", style = MaterialTheme.typography.labelLarge, color = Muted)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.photoPaths) { path ->
                    Box(modifier = Modifier.size(110.dp)) {
                        // BELUM DIAJARKAN: AsyncImage (Coil) menampilkan File dari penyimpanan HP
                        AsyncImage(
                            model = File(path),
                            contentDescription = "Foto",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp))
                                .border(2.dp, Ink, RoundedCornerShape(16.dp)),
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(White)
                                .border(1.dp, Ink, CircleShape)
                                .clickable { vm.removePhoto(path) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Hapus foto", modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            Text("Simpan ke folder", style = MaterialTheme.typography.labelLarge, color = Muted)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.subjects) { subject ->
                    SelectChip(
                        text = "${subject.name} · ${subject.color.label()}",
                        selected = subject.id == state.selectedSubjectId,
                        color = subject.color.toColor(),
                    ) { vm.selectSubject(subject.id) }
                }
            }
            // state memakai "by" (delegasi), jadi tidak bisa smart cast; pakai ?.let
            state.errorMessage?.let { message ->
                Text(message, color = Cherry, style = MaterialTheme.typography.labelMedium)
            }
        }

        PrimaryButton(
            text = if (state.isSaving) "Menyimpan..." else "Simpan ke folder",
            onClick = { vm.savePhotosOnly(onSaved) },
            enabled = !state.isSaving && state.photoPaths.isNotEmpty() && state.selectedSubjectId != null,
            modifier = Modifier.padding(vertical = 12.dp),
        )
    }
}
