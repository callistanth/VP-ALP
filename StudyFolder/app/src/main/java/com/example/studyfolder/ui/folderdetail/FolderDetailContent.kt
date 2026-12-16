package com.example.studyfolder.ui.folderdetail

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
) {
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
                RoundIconButton(Icons.Rounded.Edit, "Ubah folder", onEdit)
                Spacer(Modifier.width(8.dp))
                RoundIconButton(Icons.Rounded.Delete, "Hapus folder", onDelete)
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
        if (state.isLoading) item { LoadingRow() }
        if (state.errorMessage != null) item { ErrorCard(state.errorMessage, onRetry) }
        if (!state.isLoading && state.tasks.isEmpty()) {
            item {
                Text(
                    "Belum ada tugas di folder ini. Tekan tombol kamera untuk menambah.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted,
                )
            }
        }
        items(state.tasks) { task ->
            FolderTaskCard(task, now, onClick = { onTaskClick(task.id) }, onToggleDone = { onToggleDone(task.id) })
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
