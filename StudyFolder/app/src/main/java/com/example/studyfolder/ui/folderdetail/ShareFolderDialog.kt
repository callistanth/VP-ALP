package com.example.studyfolder.ui.folderdetail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studyfolder.data.model.Member
import com.example.studyfolder.data.model.Subject
import com.example.studyfolder.ui.components.SelectChip
import com.example.studyfolder.ui.components.toColor
import com.example.studyfolder.ui.theme.Cherry
import com.example.studyfolder.ui.theme.Ink
import com.example.studyfolder.ui.theme.Muted

/** Teks peran untuk ditampilkan. */
fun roleLabel(role: String): String = when (role) {
    "owner" -> "Pemilik"
    "editor" -> "Bisa menambah"
    else -> "Bisa lihat"
}

/**
 * Dialog bagikan folder (fitur #15, Callista).
 * Pemilik: buat kode undangan + pilih akses, atau matikan kode. Semua anggota: lihat daftar anggota.
 */
@Composable
fun ShareFolderDialog(
    subject: Subject,
    members: List<Member>,
    onCreateCode: (String) -> Unit,
    onRemoveCode: () -> Unit,
    onDismiss: () -> Unit,
) {
    var role by remember { mutableStateOf(subject.shareRole) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Bagikan ${subject.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (subject.isOwner) {
                    if (subject.inviteCode == null) {
                        Text("Buat kode, lalu kirim ke teman. Teman memasukkan kode di layar Folder.")
                        Text("Akses teman", style = MaterialTheme.typography.labelLarge, color = Muted)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SelectChip("Bisa lihat", role == "viewer", subject.color.toColor()) { role = "viewer" }
                            SelectChip("Bisa menambah", role == "editor", subject.color.toColor()) { role = "editor" }
                        }
                        TextButton(onClick = { onCreateCode(role) }) {
                            Text("Buat kode undangan", fontWeight = FontWeight.Bold, color = Ink)
                        }
                    } else {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(2.dp, Ink),
                            colors = CardDefaults.cardColors(containerColor = subject.color.toColor()),
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                Text("Kode undangan", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    subject.inviteCode,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 4.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Text("Akses: ${roleLabel(subject.shareRole)}", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        TextButton(onClick = onRemoveCode) { Text("Matikan kode", color = Cherry) }
                    }
                }
                Text("Anggota (${members.size})", style = MaterialTheme.typography.labelLarge, color = Muted)
                for (member in members) {
                    Row {
                        Text(member.name, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                        Text(roleLabel(member.role), style = MaterialTheme.typography.labelMedium, color = Muted)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        },
    )
}
