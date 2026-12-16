package com.example.studyfolder.ui.progress

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Layar Progres (fitur #16 streak, #17 XP dan level, #18 strip 7 hari, #19 lencana; Angel).
 * Semua dihitung dari data tugas dan catatan di backend (createdAt dan doneAt).
 * Belum: layar perayaan "Yeay, tugas selesai!", bagikan ke teman.
 */
@Composable
fun ProgressScreen(vm: ProgressViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    ProgressContent(state = state, onRetry = { vm.load() })
}
