package com.example.studyfolder.ui.notes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.studyfolder.data.model.FolderColor
import com.example.studyfolder.ui.components.ErrorCard
import com.example.studyfolder.ui.components.Foli
import com.example.studyfolder.ui.components.LoadingRow
import com.example.studyfolder.ui.components.RoundIconButton
import com.example.studyfolder.ui.components.SelectChip
import com.example.studyfolder.ui.components.toColor
import com.example.studyfolder.ui.theme.Ink
import com.example.studyfolder.ui.theme.Lime
import com.example.studyfolder.ui.theme.Muted
import com.example.studyfolder.ui.theme.White

/** Isi layar Catatan (stateless): cari, filter per folder, grid catatan berwarna. */
@Composable
fun NotesContent(
    state: NotesUiState,
    onQueryChange: (String) -> Unit,
    onSelectSubject: (Int?) -> Unit,
    onNoteClick: (NoteItemUi) -> Unit,
    onAddClick: () -> Unit,
    onRetry: () -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Judul + tombol tambah
        item(span = { GridItemSpan(2) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Catatan", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("${state.notes.size} catatan", style = MaterialTheme.typography.labelMedium, color = Muted)
                }
                RoundIconButton(Icons.Rounded.Add, "Catatan baru", onAddClick, background = Lime)
            }
        }
        // Kolom cari
        item(span = { GridItemSpan(2) }) {
            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Cari judul atau isi catatan") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
            )
        }
        // Filter per folder
        item(span = { GridItemSpan(2) }) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    SelectChip("Semua", state.selectedSubjectId == null, Lime) { onSelectSubject(null) }
                }
                items(state.subjects) { subject ->
                    SelectChip(subject.name, state.selectedSubjectId == subject.id, subject.color.toColor()) {
                        onSelectSubject(subject.id)
                    }
                }
            }
        }
        if (state.isLoading && state.notes.isEmpty()) {
            item(span = { GridItemSpan(2) }) { LoadingRow() }
        }
        if (state.errorMessage != null) {
            item(span = { GridItemSpan(2) }) { ErrorCard(state.errorMessage, onRetry) }
        }
        if (!state.isLoading && state.notes.isEmpty()) {
            item(span = { GridItemSpan(2) }) { EmptyNotes(hasQuery = state.query.isNotBlank()) }
        }
        items(state.notes) { note ->
            NoteCard(note, onClick = { onNoteClick(note) })
        }
    }
}

@Composable
private fun NoteCard(note: NoteItemUi, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 150.dp),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.dp, Ink),
        colors = CardDefaults.cardColors(containerColor = note.color.toColor()),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                note.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                note.content,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.weight(1f, fill = false))
            Text(note.subjectName, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            Text(note.updatedLabel, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun EmptyNotes(hasQuery: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, Ink),
        colors = CardDefaults.cardColors(containerColor = White),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Foli(color = FolderColor.Pink, modifier = Modifier.size(80.dp))
            Text(
                text = if (hasQuery) "Catatan tidak ditemukan." else "Belum ada catatan. Tekan + untuk mulai menulis.",
                textAlign = TextAlign.Center,
            )
        }
    }
}
