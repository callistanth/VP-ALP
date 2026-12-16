package com.example.studyfolder.data

import com.example.studyfolder.data.remote.ApiClient
import com.example.studyfolder.data.remote.LoginRequest
import com.example.studyfolder.data.remote.RegisterRequest
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import retrofit2.HttpException

/** Login, daftar, dan logout (Angel). */
object AuthRepository {

    private val _loggedIn = MutableStateFlow(false)
    /** true kalau ada token tersimpan. AppNavHost memakai ini untuk pindah ke layar Masuk saat logout. */
    val loggedIn: StateFlow<Boolean> = _loggedIn.asStateFlow()

    /**
     * Saat aplikasi dibuka: kalau masih ada token di TokenStore, anggap sudah login
     * -> AppNavHost langsung membuka Beranda, bukan layar Masuk. Dipanggil MainActivity setelah TokenStore.init.
     */
    fun restore() {
        _loggedIn.value = TokenStore.token != null
    }

    val userName: String
        get() = TokenStore.userName

    val email: String
        get() = TokenStore.email

    /**
     * LOGIN
     * 1. POST /auth/login { email, password }.
     * 2. Backend mencocokkan password (bcrypt) lalu membalas accessToken (JWT, berlaku 30 hari) + data user.
     * 3. Token, nama, dan email disimpan di TokenStore.
     * 4. authCall mengubah loggedIn jadi true. Mulai sekarang ApiClient menempelkan token ke setiap request.
     */
    suspend fun login(email: String, password: String): Result<Unit> = authCall {
        val response = ApiClient.api.login(LoginRequest(email.trim(), password))
        TokenStore.save(response.accessToken, response.user.name, response.user.email)
    }

    /**
     * DAFTAR
     * Sama seperti login, tapi POST /auth/register { name, email, password }.
     * Backend menyimpan password dalam bentuk hash lalu langsung membalas token, jadi setelah daftar user otomatis masuk.
     * Email yang sudah dipakai -> 409.
     */
    suspend fun register(name: String, email: String, password: String): Result<Unit> = authCall {
        val response = ApiClient.api.register(RegisterRequest(name.trim(), email.trim(), password))
        TokenStore.save(response.accessToken, response.user.name, response.user.email)
    }

    /**
     * LOGOUT
     * 1. Hapus token dari TokenStore.
     * 2. Kosongkan semua data di StudyRepository.
     * 3. loggedIn = false -> LaunchedEffect di AppNavHost pindah ke layar Masuk.
     * Tidak perlu memanggil server: token cukup dibuang dari HP.
     */
    fun logout() {
        TokenStore.clear()
        StudyRepository.clear()
        _loggedIn.value = false
    }

    /**
     * Dipanggil safeCall di StudyRepository kalau server membalas 401
     * (token kedaluwarsa / tidak valid) -> logout otomatis.
     */
    fun onUnauthorized() {
        if (_loggedIn.value) logout()
    }

    /**
     * Jalankan login / daftar, lalu ubah error jadi pesan:
     * 401 = email atau password salah, 409 = email sudah terdaftar, 400 = isian tidak valid.
     */
    private suspend fun authCall(block: suspend () -> Unit): Result<Unit> {
        return try {
            block()
            _loggedIn.value = true
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.failure(Exception("Tidak bisa terhubung ke server. Pastikan backend sudah jalan."))
        } catch (e: HttpException) {
            val message = when (e.code()) {
                401 -> "Email atau password salah."
                409 -> "Email ini sudah terdaftar. Coba masuk."
                400 -> "Cek lagi isian kamu (password minimal 8 karakter)."
                else -> "Server menolak permintaan (kode ${e.code()})."
            }
            Result.failure(Exception(message))
        }
    }
}
