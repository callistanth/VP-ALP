package com.example.studyfolder.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.LocalDateTime

/**
 * Beranda dengan checklist deadline (fitur #5, Angel).
 * Sudah: kelompok Terlambat / Hari ini / Minggu ini / Nanti / Selesai, centang selesai, target hari ini.
 * Belum: data dari StudyRepository (menunggu branch callista).
 */
@Composable
fun HomeScreen(vm: HomeViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val now = remember { LocalDateTime.now() }

    HomeContent(
        state = state,
        now = now,
        onToggleDone = { id -> vm.toggleDone(id) },
    )
}
