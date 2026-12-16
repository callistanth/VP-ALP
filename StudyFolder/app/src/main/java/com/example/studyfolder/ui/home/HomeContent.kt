package com.example.studyfolder.ui.home

import com.example.studyfolder.ui.components.LoadingRow
import com.example.studyfolder.ui.components.ErrorCard
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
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
import com.example.studyfolder.ui.components.Foli
import com.example.studyfolder.ui.components.deadlineLabel
import com.example.studyfolder.ui.components.formatIndo
import com.example.studyfolder.ui.components.toColor
import com.example.studyfolder.ui.theme.Ink
import com.example.studyfolder.ui.theme.Lavender
import com.example.studyfolder.ui.theme.Lime
import com.example.studyfolder.ui.theme.Muted
import com.example.studyfolder.ui.theme.Tangerine
import com.example.studyfolder.ui.theme.White
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime

/** Isi layar Beranda (stateless): hanya menggambar dari state. */
@Composable
fun HomeContent(
    state: HomeUiState,
    now: LocalDateTime,
    onToggleDone: (Int) -> Unit,
    // ---- tambahan 50% ----
    onTaskClick: (Int) -> Unit = {},
    onRetry: () -> Unit = {},
    onSyncCalendar: () -> Unit = {},
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { HomeHeader(state.userName, state.streakDays, now.toLocalDate()) }
        item { DayStrip(now.toLocalDate()) }
        item { TargetCard(state.targetDone, state.targetTotal) }
        // 50%: status backend dan tombol sinkron kalender
        if (state.isLoading && state.sections.isEmpty()) item { LoadingRow() }
        if (state.errorMessage != null) item { ErrorCard(state.errorMessage, onRetry) }
        item { CalendarSyncCard(state.unsyncedCount, state.syncMessage, onSyncCalendar) }
        for (section in state.sections) {
            item {
                Text(
                    text = section.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            items(section.tasks) { task ->
                TaskCard(task, now, onToggleDone, onClick = { onTaskClick(task.id) })
            }
        }
    }
}

@Composable
private fun HomeHeader(userName: String, streakDays: Int, today: LocalDate) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Lime)
                .border(2.dp, Ink, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(userName.take(1), fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(formatIndo(today, "EEEE, d MMM"), style = MaterialTheme.typography.labelMedium, color = Muted)
            Text("Halo, $userName!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Card(
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(2.dp, Ink),
            colors = CardDefaults.cardColors(containerColor = White),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Tangerine, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("$streakDays hari", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** Strip 7 hari (Senin sampai Minggu) minggu ini. Hari ini berwarna gelap. */
@Composable
private fun DayStrip(today: LocalDate) {
    val monday = today.with(DayOfWeek.MONDAY)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (i in 0..6) {
            val day = monday.plusDays(i.toLong())
            val isToday = day == today
            val background = if (isToday) Ink else if (day.isBefore(today)) Lime else White
            val textColor = if (isToday) White else Ink
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(background)
                    .border(1.5.dp, Ink, RoundedCornerShape(16.dp)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(day.dayOfMonth.toString(), fontWeight = FontWeight.Bold, color = textColor)
                Text(formatIndo(day, "EEE"), style = MaterialTheme.typography.labelSmall, color = textColor)
            }
        }
    }
}

@Composable
private fun TargetCard(done: Int, total: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, Ink),
        colors = CardDefaults.cardColors(containerColor = Lavender),
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Target hari ini", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("$done dari $total tugas selesai", style = MaterialTheme.typography.bodySmall)
                LinearProgressIndicator(
                    progress = { if (total == 0) 0f else done.toFloat() / total },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = Ink,
                    trackColor = White,
                )
            }
            Spacer(Modifier.width(12.dp))
            Foli(color = FolderColor.Yellow, modifier = Modifier.size(72.dp))
        }
    }
}

/** Kartu satu tugas (Card, Week 4) dengan Checkbox untuk menandai selesai. */
@Composable
private fun TaskCard(task: TaskItemUi, now: LocalDateTime, onToggleDone: (Int) -> Unit, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(2.dp, Ink),
        colors = CardDefaults.cardColors(containerColor = groupOf(task, now).toColor()), // warna = urgensi deadline
    ) {
        Row(
            modifier = Modifier.padding(start = 4.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = task.isDone,
                onCheckedChange = { onToggleDone(task.id) },
                colors = CheckboxDefaults.colors(checkedColor = Ink, uncheckedColor = Ink, checkmarkColor = White),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textDecoration = if (task.isDone) TextDecoration.LineThrough else null,
                )
                // Titik kecil berwarna folder, supaya tetap tahu tugas ini dari folder mana
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(task.color.toColor())
                            .border(1.dp, Ink, CircleShape),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(task.subjectName, style = MaterialTheme.typography.labelMedium)
                }
                Text("${task.photoCount} foto", style = MaterialTheme.typography.labelSmall, color = Muted)
            }
            Text(
                text = deadlineLabel(task.deadline, now),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

/** 50%: kartu sinkron kalender (fitur #4, Angel). */
@Composable
private fun CalendarSyncCard(unsyncedCount: Int, message: String?, onSync: () -> Unit) {
    Card(
        onClick = onSync,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(2.dp, Ink),
        colors = CardDefaults.cardColors(containerColor = White),
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Sinkron ke kalender HP", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    text = message ?: "$unsyncedCount deadline belum masuk kalender",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                )
            }
            Icon(Icons.Rounded.Sync, contentDescription = "Sinkron")
        }
    }
}
