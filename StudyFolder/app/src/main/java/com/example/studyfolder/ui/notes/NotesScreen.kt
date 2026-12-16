package com.example.studyfolder.ui.notes

import androidx.compose.runtime.Composable
import com.example.studyfolder.data.model.FolderColor
import com.example.studyfolder.ui.components.ComingSoon

@Composable
fun NotesScreen() {
    ComingSoon(
        title = "Catatan",
        message = "Catatan teks segera hadir. Foli lagi siapin kertasnya!",
        color = FolderColor.Pink,
    )
}
