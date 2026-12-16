package com.example.studyfolder.ui.camera

import android.content.Context
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File

// BELUM DIAJARKAN: seluruh file ini (CameraX dan AndroidView)

/** Pratinjau kamera. AndroidView menampilkan View Android lama (PreviewView) di dalam Compose. */
@Composable
fun CameraXPreview(controller: LifecycleCameraController) {
    val lifecycleOwner = LocalLifecycleOwner.current
    AndroidView(
        factory = { context ->
            PreviewView(context).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                this.controller = controller
            }
        },
        modifier = Modifier.fillMaxSize(),
    )
    // Kamera menyala saat layar tampil dan mati saat layar ditutup
    DisposableEffect(lifecycleOwner) {
        controller.bindToLifecycle(lifecycleOwner)
        onDispose { controller.unbind() }
    }
}

/** Ambil satu foto dan simpan ke [file]. */
fun takePhoto(
    controller: LifecycleCameraController,
    file: File,
    context: Context,
    onSaved: () -> Unit,
    onFailed: () -> Unit,
) {
    val options = ImageCapture.OutputFileOptions.Builder(file).build()
    controller.takePicture(
        options,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                onSaved()
            }

            override fun onError(exception: ImageCaptureException) {
                file.delete()
                onFailed()
            }
        },
    )
}
