package com.example.studyfolder.ui.progress

import androidx.compose.material.icons.automirrored.rounded.Logout
import com.example.studyfolder.ui.components.RoundIconButton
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
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.studyfolder.data.model.FolderColor
import com.example.studyfolder.ui.components.ErrorCard
import com.example.studyfolder.ui.components.Foli
import com.example.studyfolder.ui.components.LoadingRow
import com.example.studyfolder.ui.components.formatIndo
import com.example.studyfolder.ui.components.toColor
import com.example.studyfolder.ui.theme.Ink
import com.example.studyfolder.ui.theme.Lavender
import com.example.studyfolder.ui.theme.Lime
import com.example.studyfolder.ui.theme.Muted
import com.example.studyfolder.ui.theme.Sunny
import com.example.studyfolder.ui.theme.Tangerine
import com.example.studyfolder.ui.theme.White

/** Isi layar Progres (stateless). */
@Composable
fun ProgressContent(
    state: ProgressUiState,
    onRetry: () -> Unit,
    userName: String = "",
    email: String = "",
    onLogout: () -> Unit = {},
) {
    val stats = state.stats
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Progres belajar", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Masuk sebagai $userName · $email", style = MaterialTheme.typography.labelMedium, color = Muted)
                }
                // Keluar dari akun (Angel)
                RoundIconButton(Icons.AutoMirrored.Rounded.Logout, "Keluar", onLogout)
            }
        }
        if (state.isLoading && stats.taskCount == 0) item { LoadingRow() }
        if (state.errorMessage != null) item { ErrorCard(state.errorMessage, onRetry) }
        item { StreakCard(stats) }
        item { LevelCard(stats) }
        item { WeekStrip(stats.week) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatBox("Selesai", "${stats.doneCount}/${stats.taskCount}", Lime, Modifier.weight(1f))
                StatBox("Tepat waktu", "${stats.onTimeCount}", Sunny, Modifier.weight(1f))
                StatBox("Catatan", "${stats.noteCount}", Lavender, Modifier.weight(1f))
            }
        }
        item { Text("Per folder", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(stats.folders) { folder -> FolderProgressRow(folder) }
        item { Text("Lencana", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (badge in stats.badges) {
                    BadgeBox(badge, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun StreakCard(stats: ProgressStats) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, Ink),
        colors = CardDefaults.cardColors(containerColor = Tangerine),
    ) {
        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Ink)
                    Spacer(Modifier.width(6.dp))
                    Text("Streak", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text("${stats.streak} hari", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                Text("Rekor terbaik: ${stats.bestStreak} hari", style = MaterialTheme.typography.labelMedium)
            }
            Foli(color = FolderColor.Yellow, modifier = Modifier.size(80.dp))
        }
    }
}

@Composable
private fun LevelCard(stats: ProgressStats) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, Ink),
        colors = CardDefaults.cardColors(containerColor = Lavender),
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Level ${stats.level}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("${stats.xp} XP", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            LinearProgressIndicator(
                progress = { stats.xpInLevel / XP_PER_LEVEL.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = Ink,
                trackColor = White,
            )
            Text(
                "${XP_PER_LEVEL - stats.xpInLevel} XP lagi ke level ${stats.level + 1}",
                style = MaterialTheme.typography.labelMedium,
            )
            Text(
                "+$XP_SAVE_TASK simpan tugas · +$XP_WRITE_NOTE tulis catatan · +$XP_DONE_ON_TIME selesai tepat waktu",
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
            )
        }
    }
}

/** 7 hari terakhir: lingkaran Lime = hari aktif. */
@Composable
private fun WeekStrip(week: List<DayActivity>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, Ink),
        colors = CardDefaults.cardColors(containerColor = White),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            for (day in week) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(formatIndo(day.date, "EEE"), style = MaterialTheme.typography.labelSmall, color = Muted)
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (day.isActive) Lime else Color.Transparent)
                            .border(1.5.dp, Ink, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(day.date.dayOfMonth.toString(), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.dp, Ink),
        colors = CardDefaults.cardColors(containerColor = color),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun FolderProgressRow(folder: FolderProgress) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(folder.color.toColor())
                .border(1.dp, Ink, CircleShape),
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row {
                Text(folder.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("${folder.done}/${folder.total}", style = MaterialTheme.typography.labelLarge)
            }
            LinearProgressIndicator(
                progress = { if (folder.total == 0) 0f else folder.done.toFloat() / folder.total },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Ink,
                trackColor = folder.color.toColor(),
            )
        }
    }
}

@Composable
private fun BadgeBox(badge: Badge, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.dp, if (badge.unlocked) Ink else Muted),
        colors = CardDefaults.cardColors(containerColor = if (badge.unlocked) Sunny else White),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = if (badge.unlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                contentDescription = null,
                tint = if (badge.unlocked) Ink else Muted,
            )
            Text(
                badge.title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = if (badge.unlocked) Ink else Muted,
            )
        }
    }
}
