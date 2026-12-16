package com.example.studyfolder.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.example.studyfolder.data.model.FolderColor

/** Maskot Foli, gambarnya dari Figma (langkah 4). */
@Composable
fun Foli(color: FolderColor, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(color.foliImage()),
        contentDescription = "Maskot Foli",
        modifier = modifier,
    )
}
