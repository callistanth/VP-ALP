package com.example.studyfolder.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Menyimpan token login di HP supaya tidak perlu login ulang setiap buka aplikasi (Angel).
 * BELUM DIAJARKAN: SharedPreferences = penyimpanan kecil key-value bawaan Android.
 */
object TokenStore {
    private const val FILE = "studyfolder_auth"
    private const val KEY_TOKEN = "token"
    private const val KEY_NAME = "name"
    private const val KEY_EMAIL = "email"

    private var prefs: SharedPreferences? = null

    /** Dipanggil sekali di MainActivity sebelum layar pertama tampil. */
    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    }

    val token: String?
        get() = prefs?.getString(KEY_TOKEN, null)
    val userName: String
        get() = prefs?.getString(KEY_NAME, null) ?: ""
    val email: String
        get() = prefs?.getString(KEY_EMAIL, null) ?: ""

    /**
     * Simpan token + nama + email setelah login / daftar berhasil. apply() = ditulis di background.
     */
    fun save(token: String, name: String, email: String) {
        prefs?.edit()?.putString(KEY_TOKEN, token)?.putString(KEY_NAME, name)?.putString(KEY_EMAIL, email)?.apply()
    }

    /**
     * LOGOUT: hapus semua isi penyimpanan login.
     */
    fun clear() {
        prefs?.edit()?.clear()?.apply()
    }
}
