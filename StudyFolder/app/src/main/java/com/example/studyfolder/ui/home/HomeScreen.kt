package com.example.studyfolder.ui.home

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studyfolder.data.DeviceCalendarSync
import java.time.LocalDateTime

private val CalendarPermissions = arrayOf(Manifest.permission.READ_CALENDAR, Manifest.permission.WRITE_CALENDAR)

/**
 * Beranda dengan checklist deadline (fitur #5) dan sinkron kalender (fitur #4), Angel.
 * 20%: kelompok Terlambat / Hari ini / Minggu ini / Nanti / Selesai, centang selesai, target hari ini.
 * 50%: data dari backend, loading & error, buka detail tugas, tombol sinkron ke kalender HP.
 * Belum: pengingat (notifikasi), streak asli.
 */
@Composable
fun HomeScreen(
    onTaskClick: (Int) -> Unit,
    vm: HomeViewModel = viewModel(),
) {
    val context = LocalContext.current
    val state by vm.uiState.collectAsStateWithLifecycle()
    val now = remember { LocalDateTime.now() }

    // BELUM DIAJARKAN: minta izin kalender ke pengguna
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        if (result.values.all { it }) {
            vm.syncToCalendar(DeviceCalendarSync(context))
        } else {
            vm.showSyncMessage("Izin kalender ditolak")
        }
    }

    HomeContent(
        state = state,
        now = now,
        onToggleDone = { id -> vm.toggleDone(id) },
        onTaskClick = onTaskClick,
        onRetry = { vm.load() },
        onSyncCalendar = {
            val granted = CalendarPermissions.all {
                ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
            }
            if (granted) vm.syncToCalendar(DeviceCalendarSync(context)) else permissionLauncher.launch(CalendarPermissions)
        },
    )
}
