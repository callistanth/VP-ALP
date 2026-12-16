package com.example.studyfolder.ui.folder

import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import com.example.studyfolder.ui.components.label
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.studyfolder.ui.components.ErrorCard
import com.example.studyfolder.ui.components.Foli
import com.example.studyfolder.ui.components.LoadingRow
import com.example.studyfolder.ui.components.PrimaryButton
import com.example.studyfolder.ui.components.RoundIconButton
import com.example.studyfolder.ui.components.toColor
import com.example.studyfolder.ui.theme.Ink
import com.example.studyfolder.ui.theme.Muted
import com.example.studyfolder.ui.theme.White

/** Isi layar Folder (stateless): grid folder mata kuliah. */
@Composable
fun FolderContent(
    state: FolderUiState,
    onFolderClick: (Int) -> Unit,
    onAddFolderClick: () -> Unit,
    onRetry: () -> Unit = {},
    onJoinClick: () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Folder kamu",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            // Gabung ke folder teman pakai kode (fitur #15)
            RoundIconButton(Icons.Rounded.GroupAdd, "Gabung pakai kode", onClick = onJoinClick)
        }
        Text(
            text = "${state.semesterLabel} · ${state.folders.size} mata kuliah",
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
        )
        Spacer(Modifier.height(12.dp))
        // 50%: status dari backend
        if (state.isLoading && state.folders.isEmpty()) LoadingRow()
        if (state.errorMessage != null) {
            ErrorCard(state.errorMessage, onRetry, Modifier.padding(bottom = 12.dp))
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 12.dp),
        ) {
            items(state.folders) { folder ->
                FolderCard(folder, onClick = { onFolderClick(folder.id) })
            }
        }
        PrimaryButton(
            text = "Folder mata kuliah baru",
            onClick = onAddFolderClick,
            icon = Icons.Rounded.Add,
            modifier = Modifier.padding(vertical = 12.dp),
        )
    }
}

@Composable
private fun FolderCard(folder: FolderItemUi, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, Ink),
        colors = CardDefaults.cardColors(containerColor = folder.color.toColor()),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Foli(color = folder.color, modifier = Modifier.size(56.dp))
                Spacer(Modifier.weight(1f))
                // Arti warna folder
                Text(
                    text = folder.color.label(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(White)
                        .border(1.dp, Ink, RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = folder.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text("${folder.taskCount} tugas · ${folder.photoCount} foto", style = MaterialTheme.typography.labelSmall)
            if (folder.sharedLabel != null) {
                Text(folder.sharedLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
            LinearProgressIndicator(
                progress = { folder.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = Ink,
                trackColor = White,
            )
            Text(folder.nextDeadline, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
    }
}
