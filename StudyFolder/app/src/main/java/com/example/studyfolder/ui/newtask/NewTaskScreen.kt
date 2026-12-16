package com.example.studyfolder.ui.newtask

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studyfolder.data.DeviceCalendarSync
import java.time.LocalDate
import java.time.LocalTime

private val CalendarPermissions = arrayOf(Manifest.permission.READ_CALENDAR, Manifest.permission.WRITE_CALENDAR)

/**
 * Form Tugas baru (fitur #3, Michelle).
 * 20%: foto dari kamera, pilih folder, judul, tanggal & jam deadline, opsi kalender & pengingat, cek isian.
 * 50%: pratinjau & hapus foto, catatan, simpan ke backend + upload foto, masuk kalender HP, buka detail tugas.
 * Belum: pengingat (notifikasi) benar-benar dijadwalkan.
 */
@Composable
fun NewTaskScreen(
    onBack: () -> Unit,
    onSaved: (Int) -> Unit,
    vm: AddTaskViewModel = viewModel(),
) {
    val context = LocalContext.current
    val state by vm.uiState.collectAsStateWithLifecycle()

    // BELUM DIAJARKAN: izin kalender. Kalau ditolak, tugas tetap disimpan tanpa kalender.
    val calendarPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        val granted = result.values.all { it }
        vm.save(calendar = if (granted) DeviceCalendarSync(context) else null, onSaved = onSaved)
    }

    NewTaskContent(
        state = state,
        onBack = onBack,
        onSelectSubject = { id -> vm.selectSubject(id) },
        onTitleChange = { text -> vm.setTitle(text) },
        onPickDate = {
            // BELUM DIAJARKAN: dialog kalender bawaan Android (bulan dihitung dari 0)
            DatePickerDialog(
                context,
                { _, year, month, day -> vm.setDeadlineDate(LocalDate.of(year, month + 1, day)) },
                state.deadline.year,
                state.deadline.monthValue - 1,
                state.deadline.dayOfMonth,
            ).show()
        },
        onPickTime = {
            // BELUM DIAJARKAN: dialog jam bawaan Android
            TimePickerDialog(
                context,
                { _, hour, minute -> vm.setDeadlineTime(LocalTime.of(hour, minute)) },
                state.deadline.hour,
                state.deadline.minute,
                true,
            ).show()
        },
        onAddToCalendarChange = { checked -> vm.setAddToCalendar(checked) },
        onRemindMeChange = { checked -> vm.setRemindMe(checked) },
        onAddPhoto = onBack, // kembali ke kamera untuk menambah foto
        onRemovePhoto = { path -> vm.removePhoto(path) },
        onNoteChange = { text -> vm.setNote(text) },
        onSave = {
            val hasCalendarPermission = CalendarPermissions.all {
                ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
            }
            if (state.addToCalendar && !hasCalendarPermission) {
                calendarPermissionLauncher.launch(CalendarPermissions)
            } else {
                vm.save(calendar = if (hasCalendarPermission) DeviceCalendarSync(context) else null, onSaved = onSaved)
            }
        },
    )
}
