package com.example.studyfolder.ui.progress

import androidx.compose.runtime.Composable
import com.example.studyfolder.data.model.FolderColor
import com.example.studyfolder.ui.components.ComingSoon

@Composable
fun ProgressScreen() {
    ComingSoon(
        title = "Progres belajar",
        message = "Streak, XP, dan lencana segera hadir.",
        color = FolderColor.Yellow,
    )
}
