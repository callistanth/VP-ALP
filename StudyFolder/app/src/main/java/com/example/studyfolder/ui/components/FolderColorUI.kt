package com.example.studyfolder.ui.components

import androidx.compose.ui.graphics.Color
import com.example.studyfolder.R
import com.example.studyfolder.data.model.FolderColor
import com.studyfolder.ui.theme.Lavender
import com.studyfolder.ui.theme.Lime
import com.studyfolder.ui.theme.Pink
import com.studyfolder.ui.theme.Sunny

fun FolderColor.toColor(): Color = when (this) {
    FolderColor.Lime -> Lime
    FolderColor.Pink -> Pink
    FolderColor.Lavender -> Lavender
    FolderColor.Yellow -> Sunny
}

fun FolderColor.foliImage(): Int = when (this) {
    FolderColor.Lime -> R.drawable.foli_lime
    FolderColor.Pink -> R.drawable.foli_pink
    FolderColor.Lavender -> R.drawable.foli_lavender
    FolderColor.Yellow -> R.drawable.foli_yellow
}