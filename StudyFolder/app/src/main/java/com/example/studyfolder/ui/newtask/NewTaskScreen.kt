package com.example.studyfolder.ui.newtask

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.LocalDate
import java.time.LocalTime

/**
 * Form Tugas baru (fitur #3, Michelle).
 * Sudah: foto dari kamera, pilih folder, judul, tanggal & jam deadline, opsi kalender & pengingat, cek isian.
 * Belum: simpan ke StudyRepository (menunggu branch callista), catatan opsional, hapus foto.
 */
@Composable
fun NewTaskScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    vm: AddTaskViewModel = viewModel(),
) {
    val context = LocalContext.current
    val state by vm.uiState.collectAsStateWithLifecycle()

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
        onSave = {
            if (vm.save()) onSaved()
        },
    )
}
