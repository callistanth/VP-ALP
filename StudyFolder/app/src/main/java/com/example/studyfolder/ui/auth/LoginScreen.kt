package com.example.studyfolder.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studyfolder.data.model.FolderColor
import com.example.studyfolder.ui.components.Foli
import com.example.studyfolder.ui.components.PrimaryButton
import com.example.studyfolder.ui.theme.Cherry
import com.example.studyfolder.ui.theme.Ink
import com.example.studyfolder.ui.theme.Muted
import com.example.studyfolder.ui.theme.White

/**
 * Layar Masuk / Daftar (Angel). Tampil kalau belum login, atau setelah logout.
 * Token disimpan di HP (TokenStore), jadi berikutnya langsung masuk Beranda.
 */
@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    vm: AuthViewModel = viewModel(),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    LoginContent(
        state = state,
        onNameChange = { vm.setName(it) },
        onEmailChange = { vm.setEmail(it) },
        onPasswordChange = { vm.setPassword(it) },
        onSubmit = { vm.submit(onLoggedIn) },
        onToggleMode = { vm.toggleMode() },
    )
}

/** Isi layar Masuk / Daftar (stateless). */
@Composable
fun LoginContent(
    state: AuthUiState,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onToggleMode: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Spacer(Modifier.size(24.dp))
        Foli(color = FolderColor.Yellow, modifier = Modifier.size(110.dp))
        Text("StudyFolder", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            if (state.isRegister) "Buat akun supaya bisa berbagi folder dengan teman" else "Masuk untuk lanjut belajar bareng Foli",
            textAlign = TextAlign.Center,
            color = Muted,
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(2.dp, Ink),
            colors = CardDefaults.cardColors(containerColor = White),
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (state.isRegister) {
                    OutlinedTextField(
                        value = state.name,
                        onValueChange = onNameChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nama") },
                        singleLine = true,
                    )
                }
                OutlinedTextField(
                    value = state.email,
                    onValueChange = onEmailChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Email") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                )
                // BELUM DIAJARKAN: PasswordVisualTransformation menyembunyikan password jadi titik-titik
                OutlinedTextField(
                    value = state.password,
                    onValueChange = onPasswordChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(if (state.isRegister) "Password (minimal 8 karakter)" else "Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                )
                if (state.errorMessage != null) {
                    Text(state.errorMessage, color = Cherry, style = MaterialTheme.typography.labelMedium)
                }
                PrimaryButton(
                    text = when {
                        state.isLoading -> "Tunggu sebentar..."
                        state.isRegister -> "Daftar"
                        else -> "Masuk"
                    },
                    onClick = onSubmit,
                    enabled = state.canSubmit,
                )
            }
        }

        TextButton(onClick = onToggleMode) {
            Text(
                if (state.isRegister) "Sudah punya akun? Masuk" else "Belum punya akun? Daftar",
                color = Ink,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
