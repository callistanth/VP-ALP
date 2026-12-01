package com.example.studyfolder.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.example.studyfolder.data.model.FolderColor

@Composable
fun Foli(color: FolderColor, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(color.foliImage()),
        contentDescription = "Maskot Foli",
        modifier = modifier,
    )
}