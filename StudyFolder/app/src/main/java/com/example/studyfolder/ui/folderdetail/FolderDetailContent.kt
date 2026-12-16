package com.example.studyfolder.ui.folderdetail

import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material.icons.rounded.Close
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.example.studyfolder.ui.components.formatIndo
import com.example.studyfolder.ui.components.SelectChip
import com.example.studyfolder.data.model.FolderPhoto
import com.example.studyfolder.data.model.Note
import com.example.studyfolder.ui.components.label
import com.example.studyfolder.ui.home.toColor
import com.example.studyfolder.ui.home.groupOf
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.studyfolder.data.model.FolderColor
import com.example.studyfolder.data.model.Task
import com.example.studyfolder.ui.components.ErrorCard
import com.example.studyfolder.ui.components.Foli
import com.example.studyfolder.ui.components.LoadingRow
import com.example.studyfolder.ui.components.RoundIconButton
import com.example.studyfolder.ui.components.deadlineLabel
import com.example.studyfolder.ui.components.toColor
import com.example.studyfolder.ui.theme.Ink
import com.example.studyfolder.ui.theme.Muted
import com.example.studyfolder.ui.theme.White
import java.time.LocalDateTime

/** Isi layar isi folder (stateless). */
@Composable
fun FolderDetailContent(
    state: FolderDetailUiState,
    now: LocalDateTime,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onRetry: () -> Unit,
    onTaskClick: (Int) -> Unit,
    onToggleDone: (Int) -> Unit,
    // ---- tab Catatan dan Foto ----
    onSelectTab: (FolderTab) -> Unit = {},
    onNoteClick: (Int) -> Unit = {},
    onDeletePhoto: (Int) -> Unit = {},
    onShare: () -> Unit = {},
    onLeave: () -> Unit = {},
) {
    val isOwner = state.subject?.isOwner ?: true
    val color = state.subject?.color ?: FolderColor.Lime
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RoundIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali", onBack)
                Spacer(Modifier.weight(1f))
                RoundIconButton(Icons.Rounded.Share, "Bagikan folder", onShare)
                Spacer(Modifier.width(8.dp))
                if (isOwner) {
                    // Ubah dan hapus hanya untuk pemilik
                    RoundIconButton(Icons.Rounded.Edit, "Ubah folder", onEdit)
                    Spacer(Modifier.width(8.dp))
                    RoundIconButton(Icons.Rounded.Delete, "Hapus folder", onDelete)
                } else {
                    RoundIconButton(Icons.AutoMirrored.Rounded.Logout, "Keluar dari folder", onLeave)
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(2.dp, Ink),
                colors = CardDefaults.cardColors(containerColor = color.toColor()),
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            state.subject?.name ?: "Memuat...",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text("${state.doneCount} dari ${state.tasks.size} tugas selesai", style = MaterialTheme.typography.bodySmall)
                        state.subject?.let { subject ->
                            val shareText = when {
                                !subject.isOwner -> "Folder dari teman · ${roleLabel(subject.role)}"
                                subject.memberCount > 1 -> "Dibagikan ke ${subject.memberCount - 1} teman"
                                else -> null
                            }
                            if (shareText != null) {
                                Text(shareText, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                        LinearProgressIndicator(
                            progress = { if (state.tasks.isEmpty()) 0f else state.doneCount.toFloat() / state.tasks.size },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = Ink,
                            trackColor = White,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Foli(color = color, modifier = Modifier.size(72.dp))
                        Text(color.label(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        // Tab: Tugas / Catatan / Foto
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (tab in FolderTab.entries) {
                    val count = when (tab) {
                        FolderTab.Tasks -> state.tasks.size
                        FolderTab.Notes -> state.notes.size
                        FolderTab.Photos -> state.photos.size
                    }
                    SelectChip("${tab.label} ($count)", tab == state.selectedTab, color.toColor()) { onSelectTab(tab) }
                }
            }
        }
        if (state.isLoading) item { LoadingRow() }
        if (state.errorMessage != null) item { ErrorCard(state.errorMessage, onRetry) }
        when (state.selectedTab) {
            FolderTab.Tasks -> {
                if (!state.isLoading && state.tasks.isEmpty()) {
                    item { EmptyText("Belum ada tugas di folder ini. Tekan tombol kamera lalu pilih Tugas.") }
                }
                items(state.tasks) { task ->
                    FolderTaskCard(task, now, onClick = { onTaskClick(task.id) }, onToggleDone = { onToggleDone(task.id) })
                }
            }
            FolderTab.Notes -> {
                if (state.notes.isEmpty()) {
                    item { EmptyText("Belum ada catatan. Tulis dari tab Catatan, atau kamera lalu pilih Catatan.") }
                }
                items(state.notes) { note ->
                    FolderNoteCard(note, color, onClick = { onNoteClick(note.id) })
                }
            }
            FolderTab.Photos -> {
                if (state.isPhotosLoading && state.photos.isEmpty()) item { LoadingRow() }
                if (!state.isPhotosLoading && state.photos.isEmpty()) {
                    item { EmptyText("Belum ada foto. Tekan tombol kamera lalu pilih Foto saja.") }
                }
                // Grid 3 kolom dibuat dari baris-baris berisi 3 foto
                items(state.photos.chunked(3)) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (photo in row) {
                            PhotoTile(photo, onDelete = { onDeletePhoto(photo.id) }, modifier = Modifier.weight(1f))
                        }
                        // kotak kosong supaya baris terakhir tetap rata
                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderTaskCard(task: Task, now: LocalDateTime, onClick: () -> Unit, onToggleDone: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.dp, Ink),
        colors = CardDefaults.cardColors(containerColor = groupOf(task.deadline, task.isDone, now).toColor()), // warna = urgensi
    ) {
        Row(
            modifier = Modifier.padding(start = 4.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = task.isDone,
                onCheckedChange = { onToggleDone() },
                colors = CheckboxDefaults.colors(checkedColor = Ink, uncheckedColor = Ink, checkmarkColor = White),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    task.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textDecoration = if (task.isDone) TextDecoration.LineThrough else null,
                )
                Text("${task.photoPaths.size} foto", style = MaterialTheme.typography.labelSmall, color = Muted)
            }
            Text(deadlineLabel(task.deadline, now), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EmptyText(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = Muted)
}

@Composable
private fun FolderNoteCard(note: Note, color: FolderColor, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.dp, Ink),
        colors = CardDefaults.cardColors(containerColor = color.toColor()),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(note.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(note.content, style = MaterialTheme.typography.bodySmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Text(
                "${note.photoPaths.size} foto · ${formatIndo(note.updatedAt, "d MMM, HH:mm")}",
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
            )
        }
    }
}

/** Satu foto di tab Foto, dengan label asal foto dan tombol hapus. */
@Composable
private fun PhotoTile(photo: FolderPhoto, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.aspectRatio(1f)) {
        // BELUM DIAJARKAN: AsyncImage (Coil) menampilkan foto dari URL server
        AsyncImage(
            model = photo.url,
            contentDescription = "Foto",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(14.dp))
                .border(2.dp, Ink, RoundedCornerShape(14.dp)),
        )
        Text(
            text = when (photo.source) {
                "task" -> "Tugas"
                "note" -> "Catatan"
                else -> "Foto"
            },
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(6.dp)
                .clip(RoundedCornerShape(50))
                .background(White)
                .border(1.dp, Ink, RoundedCornerShape(50))
                .padding(horizontal = 6.dp, vertical = 2.dp),
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(White)
                .border(1.dp, Ink, CircleShape)
                .clickable { onDelete() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Close, contentDescription = "Hapus foto", modifier = Modifier.size(14.dp))
        }
    }
}
