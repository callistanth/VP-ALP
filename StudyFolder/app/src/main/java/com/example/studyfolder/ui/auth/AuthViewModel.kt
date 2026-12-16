package com.example.studyfolder.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyfolder.data.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** ViewModel layar Masuk / Daftar (Angel). */
class AuthViewModel(
    private val repository: AuthRepository = AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    /**
     * Ganti tampilan antara Masuk dan Daftar (kolom nama hanya muncul saat Daftar).
     */
    fun toggleMode() {
        _uiState.value = _uiState.value.copy(isRegister = !_uiState.value.isRegister, errorMessage = null)
    }

    fun setName(text: String) {
        _uiState.value = _uiState.value.copy(name = text, errorMessage = null)
    }

    fun setEmail(text: String) {
        _uiState.value = _uiState.value.copy(email = text, errorMessage = null)
    }

    fun setPassword(text: String) {
        _uiState.value = _uiState.value.copy(password = text, errorMessage = null)
    }

    /**
     * Tombol Masuk / Daftar.
     * 1. Cek di HP dulu: saat daftar, password minimal 8 karakter.
     * 2. isLoading = true supaya tombol menampilkan loading.
     * 3. Panggil AuthRepository.register() atau login() sesuai mode.
     * 4. Berhasil: form dikosongkan lalu onSuccess() -> pindah ke Beranda. Gagal: tampilkan pesan error.
     */
    fun submit(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.isRegister && state.password.length < 8) {
            _uiState.value = state.copy(errorMessage = "Password minimal 8 karakter")
            return
        }
        _uiState.value = state.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            val result = if (state.isRegister) {
                repository.register(state.name, state.email, state.password)
            } else {
                repository.login(state.email, state.password)
            }
            result
                .onSuccess {
                    _uiState.value = AuthUiState()
                    onSuccess()
                }
                .onFailure { e -> _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message) }
        }
    }
}
