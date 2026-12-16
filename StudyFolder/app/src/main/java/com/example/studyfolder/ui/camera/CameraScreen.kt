package com.example.studyfolder.ui.camera

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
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
 * 20%: izin kamera, pratinjau, ambil beberapa foto, flash, foto terbawa ke form.
 * 50%: impor beberapa foto dari galeri, folder diambil dari backend (hapus foto ada di form Tugas baru).
 * Sekarang: setelah memotret, pilih simpan sebagai Tugas, Catatan, atau Foto saja.
 * Belum: crop, impor PDF (#10).
 */
@Composable
fun CameraScreen(
    onClose: () -> Unit,
    onChooseTask: () -> Unit,
    onChooseNote: () -> Unit,
    onChoosePhotoOnly: () -> Unit,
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
    // 50%: pilih beberapa foto dari galeri
    // BELUM DIAJARKAN: Photo Picker bawaan Android, tidak perlu izin tambahan
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10),
    ) { uris ->
        for (uri in uris) {
            val path = PhotoStorage.copyFromGallery(context, uri)
            if (path != null) vm.addPhoto(path)
        }
    }

    var flashOn by remember { mutableStateOf(false) }
    var showChoice by remember { mutableStateOf(false) }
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
        onImport = {
            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onNext = { showChoice = true },
        preview = {
            if (hasPermission) CameraXPreview(controller) else PreviewPlaceholder()
        },
    )

    // Pilihan setelah memotret
    if (showChoice) {
        CameraChoiceDialog(
            photoCount = state.photoPaths.size,
            onTask = {
                showChoice = false
                onChooseTask()
            },
            onNote = {
                showChoice = false
                onChooseNote()
            },
            onPhotoOnly = {
                showChoice = false
                onChoosePhotoOnly()
            },
            onDismiss = { showChoice = false },
        )
    }
}
