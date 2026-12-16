package com.example.studyfolder.ui.camera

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.studyfolder.ui.components.RoundIconButton
import com.example.studyfolder.ui.theme.CameraDark
import com.example.studyfolder.ui.theme.Cream
import com.example.studyfolder.ui.theme.Ink
import com.example.studyfolder.ui.theme.Lime
import com.example.studyfolder.ui.theme.White

/**
 * Isi layar Kamera (stateless).
 * [preview] diisi pratinjau kamera asli di branch michelle. Di main isinya placeholder.
 */
@Composable
fun CameraContent(
    folderName: String,
    photoCount: Int,
    flashOn: Boolean,
    tip: String,
    onClose: () -> Unit,
    onPickFolder: () -> Unit,
    onToggleFlash: () -> Unit,
    onShutter: () -> Unit,
    onImport: () -> Unit,
    onNext: () -> Unit,
    preview: @Composable () -> Unit = { PreviewPlaceholder() },
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Bar atas: tutup, pilih folder, flash
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            DarkIconButton(Icons.Rounded.Close, "Tutup", onClose)
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Lime)
                    .clickable { onPickFolder() }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(folderName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Pilih folder", modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.weight(1f))
            DarkIconButton(if (flashOn) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff, "Flash", onToggleFlash)
        }

        // Jendela kamera
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(CameraDark),
        ) {
            preview()
            // Bingkai panduan dokumen
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxSize(0.8f)
                    .border(3.dp, Lime, RoundedCornerShape(16.dp)),
            )
            // Tips dari Foli
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(White)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Foli(color = FolderColor.Lime, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(6.dp))
                Text(tip, style = MaterialTheme.typography.labelMedium)
            }
        }

        // Kontrol bawah: impor, tombol foto, jumlah foto
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DarkIconButton(Icons.Rounded.PhotoLibrary, "Impor galeri / PDF", onImport)
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .border(4.dp, White, CircleShape)
                    .padding(8.dp)
                    .clip(CircleShape)
                    .background(White)
                    .clickable { onShutter() },
            )
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Cream),
                contentAlignment = Alignment.Center,
            ) {
                Text("$photoCount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }

        Button(
            onClick = onNext,
            enabled = photoCount > 0,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Ink),
        ) {
            Text("Lanjut ($photoCount foto)", fontWeight = FontWeight.Bold)
            Icon(Icons.Rounded.ChevronRight, contentDescription = null)
        }
    }
}

@Composable
private fun DarkIconButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    RoundIconButton(
        icon = icon,
        description = description,
        onClick = onClick,
        background = White.copy(alpha = 0.12f),
        tint = White,
        borderColor = White.copy(alpha = 0.3f),
    )
}

/** Pengganti pratinjau kamera (di main, dan saat izin kamera belum diberikan). */
@Composable
fun PreviewPlaceholder() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = White.copy(alpha = 0.4f), modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(8.dp))
        Text("Pratinjau kamera muncul di sini", color = White.copy(alpha = 0.6f), style = MaterialTheme.typography.bodySmall)
    }
}
