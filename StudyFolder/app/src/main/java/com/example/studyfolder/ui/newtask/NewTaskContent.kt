package com.example.studyfolder.ui.newtask

import java.io.File
import coil3.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.rounded.Close
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studyfolder.data.model.FolderColor
import com.example.studyfolder.ui.components.Foli
import com.example.studyfolder.ui.components.PrimaryButton
import com.example.studyfolder.ui.components.RoundIconButton
import com.example.studyfolder.ui.components.SelectChip
import com.example.studyfolder.ui.components.formatIndo
import com.example.studyfolder.ui.components.toColor
import com.example.studyfolder.ui.theme.Cream
import com.example.studyfolder.ui.theme.Ink
import com.example.studyfolder.ui.theme.Lavender
import com.example.studyfolder.ui.theme.Lime
import com.example.studyfolder.ui.theme.Muted
import com.example.studyfolder.ui.theme.White

/** Isi form Tugas baru (stateless). */
@Composable
fun NewTaskContent(
    state: NewTaskUiState,
    onBack: () -> Unit,
    onSelectSubject: (Int) -> Unit,
    onTitleChange: (String) -> Unit,
    onPickDate: () -> Unit,
    onPickTime: () -> Unit,
    onAddToCalendarChange: (Boolean) -> Unit,
    onRemindMeChange: (Boolean) -> Unit,
    onAddPhoto: () -> Unit,
    onSave: () -> Unit,
    // ---- tambahan 50% ----
    onRemovePhoto: (String) -> Unit = {},
    onNoteChange: (String) -> Unit = {},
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
            Spacer(Modifier.width(12.dp))
            Text("Tugas baru", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            PhotoSlots(state.photoPaths, onAddPhoto, onRemovePhoto)

            FieldLabel("Simpan ke folder")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.subjects) { subject ->
                    SelectChip(
                        text = subject.name,
                        selected = subject.id == state.selectedSubjectId,
                        color = subject.color.toColor(),
                        onClick = { onSelectSubject(subject.id) },
                    )
                }
            }

            OutlinedTextField(
                value = state.title,
                onValueChange = onTitleChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Judul tugas") },
                placeholder = { Text("mis. Latihan Integral Bab 3") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
            )

            OutlinedTextField(
                value = state.note,
                onValueChange = onNoteChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Catatan (opsional)") },
                placeholder = { Text("mis. Kerjakan nomor ganjil saja") },
                minLines = 2,
                shape = RoundedCornerShape(16.dp),
            )

            FieldLabel("Deadline")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ValueBox(Icons.Rounded.CalendarMonth, formatIndo(state.deadline, "EEE, d MMM yyyy"), onPickDate, Modifier.weight(1f))
                ValueBox(Icons.Rounded.Schedule, formatIndo(state.deadline, "HH:mm"), onPickTime, Modifier.width(120.dp))
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(2.dp, Ink),
                colors = CardDefaults.cardColors(containerColor = Lavender),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ToggleRow("Masukkan ke kalender", "Google Calendar", state.addToCalendar, onAddToCalendarChange)
                    ToggleRow("Ingatkan aku", "1 hari & 1 jam sebelum", state.remindMe, onRemindMeChange)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Foli(color = FolderColor.Yellow, modifier = Modifier.size(40.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "Simpan sekarang dan dapat +5 XP. Selesaikan sebelum deadline untuk +20 XP!",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }

        if (state.errorMessage != null) {
            Text(
                text = state.errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        PrimaryButton(
            text = if (state.isSaving) "Menyimpan..." else "Simpan tugas",
            onClick = onSave,
            enabled = state.canSave,
            modifier = Modifier.padding(vertical = 12.dp),
        )
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge, color = Muted)
}

/** 50%: pratinjau foto asli (bukan kotak kosong) dengan tombol hapus di tiap foto. */
@Composable
private fun PhotoSlots(photoPaths: List<String>, onAddPhoto: () -> Unit, onRemovePhoto: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(photoPaths) { path ->
            Box(modifier = Modifier.size(80.dp)) {
                // BELUM DIAJARKAN: AsyncImage (Coil) bisa menampilkan File dari penyimpanan HP
                AsyncImage(
                    model = File(path),
                    contentDescription = "Foto tugas",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Cream)
                        .border(2.dp, Ink, RoundedCornerShape(14.dp)),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(White)
                        .border(1.dp, Ink, CircleShape)
                        .clickable { onRemovePhoto(path) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Hapus foto", modifier = Modifier.size(14.dp))
                }
            }
        }
        item {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.5.dp, Muted, RoundedCornerShape(14.dp))
                    .clickable { onAddPhoto() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Tambah foto", tint = Muted)
            }
        }
    }
}

@Composable
private fun ValueBox(icon: ImageVector, text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(White)
            .border(1.5.dp, Ink, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Muted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = Lime, checkedThumbColor = Ink),
        )
    }
}
