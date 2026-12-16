package com.example.studyfolder.ui.progress

import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import com.example.studyfolder.data.AuthRepository
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Layar Progres (fitur #16 streak, #17 XP dan level, #18 strip 7 hari, #19 lencana; Angel).
 * Semua dihitung dari data tugas dan catatan di backend (createdAt dan doneAt).
 * Juga: tombol Keluar (logout).
 * Belum: layar perayaan "Yeay, tugas selesai!", bagikan ke teman.
 */
@Composable
fun ProgressScreen(vm: ProgressViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    var showLogoutConfirm by remember { mutableStateOf(false) }
    ProgressContent(
        state = state,
        onRetry = { vm.load() },
        userName = AuthRepository.userName,
        email = AuthRepository.email,
        onLogout = { showLogoutConfirm = true },
    )
    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text("Keluar dari akun?") },
            text = { Text("Kamu perlu masuk lagi untuk melihat folder dan tugasmu.") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutConfirm = false
                    AuthRepository.logout() // AppNavHost otomatis pindah ke layar Masuk
                }) { Text("Keluar") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) { Text("Batal") }
            },
        )
    }
}
