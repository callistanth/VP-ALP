package com.example.studyfolder.ui.components

import androidx.compose.ui.graphics.Color
import com.example.studyfolder.R
import com.example.studyfolder.data.model.FolderColor
import com.example.studyfolder.ui.theme.Lavender
import com.example.studyfolder.ui.theme.Lime
import com.example.studyfolder.ui.theme.Pink
import com.example.studyfolder.ui.theme.Sunny

/** Warna Compose untuk tiap FolderColor. */
fun FolderColor.toColor(): Color = when (this) {
    FolderColor.Lime -> Lime
    FolderColor.Pink -> Pink
    FolderColor.Lavender -> Lavender
    FolderColor.Yellow -> Sunny
}

/** Gambar Foli di res/drawable untuk tiap FolderColor. */
fun FolderColor.foliImage(): Int = when (this) {
    FolderColor.Lime -> R.drawable.foli_lime
    FolderColor.Pink -> R.drawable.foli_pink
    FolderColor.Lavender -> R.drawable.foli_lavender
    FolderColor.Yellow -> R.drawable.foli_yellow
}
