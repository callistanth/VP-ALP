package com.example.studyfolder.ui.camera

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studyfolder.data.PhotoStorage
import com.example.studyfolder.ui.newtask.AddTaskViewModel

/**
 * Kamera dalam aplikasi (fitur #2, Michelle).
 * Sudah: izin kamera, pratinjau, ambil beberapa foto, flash, foto terbawa ke form.
 * Belum: ulang/hapus foto, crop, impor galeri/PDF (#10).
 */
@Composable
fun CameraScreen(
    onClose: () -> Unit,
    onNext: () -> Unit,
    vm: AddTaskViewModel = viewModel(),
) {
    val context = LocalContext.current
    val state by vm.uiState.collectAsStateWithLifecycle()

    // BELUM DIAJARKAN: meminta izin kamera ke pengguna
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED,
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
    }
    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    // BELUM DIAJARKAN: controller CameraX
    val controller = remember {
        LifecycleCameraController(context).apply { setEnabledUseCases(CameraController.IMAGE_CAPTURE) }
    }
    var flashOn by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }

    val folderName = state.subjects.find { it.id == state.selectedSubjectId }?.name ?: "Pilih folder"

    CameraContent(
        folderName = folderName,
        photoCount = state.photoPaths.size,
        flashOn = flashOn,
        tip = if (hasPermission) "Pas! Kertasnya kebaca jelas" else "Izinkan akses kamera dulu, ya",
        onClose = {
            vm.discard()
            onClose()
        },
        onPickFolder = { vm.selectNextSubject() },
        onToggleFlash = {
            flashOn = !flashOn
            controller.imageCaptureFlashMode = if (flashOn) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF
        },
        onShutter = {
            if (!hasPermission) {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            } else if (!isCapturing) {
                isCapturing = true
                val file = PhotoStorage.newPhotoFile(context)
                takePhoto(
                    controller = controller,
                    file = file,
                    context = context,
                    onSaved = {
                        vm.addPhoto(file.absolutePath)
                        isCapturing = false
                    },
                    onFailed = { isCapturing = false },
                )
            }
        },
        onImport = { /* TODO: fitur #10 impor dari galeri atau PDF */ },
        onNext = onNext,
        preview = {
            if (hasPermission) CameraXPreview(controller) else PreviewPlaceholder()
        },
    )
}
