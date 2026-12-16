package com.example.studyfolder.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val StudyFolderColors = lightColorScheme(
    primary = Ink,
    onPrimary = White,
    secondary = Lime,
    onSecondary = Ink,
    background = Cream,
    onBackground = Ink,
    surface = White,
    onSurface = Ink,
)

@Composable
fun StudyFolderTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StudyFolderColors,
        typography = Typography, // dari Type.kt bawaan project
        content = content,
    )
}
