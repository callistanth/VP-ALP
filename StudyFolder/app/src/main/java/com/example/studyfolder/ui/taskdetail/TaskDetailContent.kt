package com.example.studyfolder.ui.taskdetail

import java.time.LocalDateTime
import com.example.studyfolder.ui.home.toColor
import com.example.studyfolder.ui.home.groupOf
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.studyfolder.data.model.FolderColor
import com.example.studyfolder.ui.components.ErrorCard
import com.example.studyfolder.ui.components.LoadingRow
import com.example.studyfolder.ui.components.PrimaryButton
import com.example.studyfolder.ui.components.RoundIconButton
import com.example.studyfolder.ui.components.formatIndo
import com.example.studyfolder.ui.components.toColor
import com.example.studyfolder.ui.theme.Ink
import com.example.studyfolder.ui.theme.Muted
import com.example.studyfolder.ui.theme.White

/** Isi layar detail tugas (stateless). */
@Composable
fun TaskDetailContent(
    state: TaskDetailUiState,
    onBack: () -> Unit,
    onDeleteTask: () -> Unit,
    onDeletePhoto: (Int) -> Unit,
    onToggleDone: () -> Unit,
    onRetry: () -> Unit,
) {
    val task = state.task
    val color = state.subject?.color ?: FolderColor.Lime
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali", onBack)
            Spacer(Modifier.weight(1f))
            if (task != null) RoundIconButton(Icons.Rounded.Delete, "Hapus tugas", onDeleteTask)
        }

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (state.isLoading && task == null) LoadingRow()
            if (state.errorMessage != null) ErrorCard(state.errorMessage, onRetry)
            if (task != null) {
                // Label folder + label urgensi
                val group = groupOf(task.deadline, task.isDone, LocalDateTime.now())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(color.toColor())
                        .border(1.5.dp, Ink, RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(state.subject?.name ?: "Tanpa folder", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(group.toColor())
                        .border(1.5.dp, Ink, RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(group.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
                }
                Text(task.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    InfoChip(Icons.Rounded.CalendarMonth, formatIndo(task.deadline, "EEEE, d MMM yyyy"))
                    InfoChip(Icons.Rounded.Schedule, formatIndo(task.deadline, "HH:mm"))
                }
                if (task.calendarEventId != null) {
                    Text("Sudah ada di kalender HP", style = MaterialTheme.typography.labelMedium, color = Muted)
                }

                Text("Foto (${task.photoPaths.size})", style = MaterialTheme.typography.labelLarge, color = Muted)
                if (task.photoPaths.isEmpty()) {
                    Text("Tidak ada foto.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        itemsIndexed(task.photoPaths) { index, url ->
                            PhotoThumb(url, onDelete = { onDeletePhoto(task.photoIds[index]) })
                        }
                    }
                }

                Text("Catatan", style = MaterialTheme.typography.labelLarge, color = Muted)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, Ink),
                    colors = CardDefaults.cardColors(containerColor = White),
                ) {
                    Text(
                        text = if (task.note.isNullOrBlank()) "Tidak ada catatan." else task.note,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }
        }

        if (task != null) {
            PrimaryButton(
                text = if (task.isDone) "Tandai belum selesai" else "Tandai selesai",
                onClick = onToggleDone,
                modifier = Modifier.padding(vertical = 12.dp),
            )
        }
    }
}

@Composable
private fun InfoChip(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

/** Satu foto dari server dengan tombol hapus kecil. */
@Composable
private fun PhotoThumb(url: String, onDelete: () -> Unit) {
    Box(modifier = Modifier.size(140.dp)) {
        // BELUM DIAJARKAN: AsyncImage (library Coil) menampilkan gambar dari URL
        AsyncImage(
            model = url,
            contentDescription = "Foto tugas",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .border(2.dp, Ink, RoundedCornerShape(16.dp)),
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(28.dp)
                .clip(CircleShape)
                .background(White)
                .border(1.5.dp, Ink, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.material3.IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "Hapus foto", modifier = Modifier.size(16.dp))
            }
        }
    }
}
