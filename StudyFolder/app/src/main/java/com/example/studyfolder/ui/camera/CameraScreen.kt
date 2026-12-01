package com.studyfolder.ui.camera

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun CameraScreen(onClose: () -> Unit, onNext: () -> Unit) {
    var photoCount by remember { mutableStateOf(0) }
    var flashOn by remember { mutableStateOf(false) }

    CameraContent(
        folderName = "Kalkulus 1",
        photoCount = photoCount,
        flashOn = flashOn,
        tip = "Pas! Kertasnya kebaca jelas",
        onClose = onClose,
        onPickFolder = {},
        onToggleFlash = { flashOn = !flashOn },
        onShutter = { photoCount++ },
        onImport = {},
        onNext = onNext,
    )
}