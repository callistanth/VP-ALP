package com.example.studyfolder.ui.auth

/** Layar Masuk / Daftar (Angel). */
data class AuthUiState(
    val isRegister: Boolean = false, // false = Masuk, true = Daftar akun baru
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
) {
    val canSubmit: Boolean
        get() = email.isNotBlank() && password.isNotBlank() && (!isRegister || name.isNotBlank()) && !isLoading
}
