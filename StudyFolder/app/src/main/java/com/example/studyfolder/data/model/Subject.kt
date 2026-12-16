package com.example.studyfolder.data.model

/** Warna folder mata kuliah, sesuai 4 warna maskot Foli. Nama enum = teks yang disimpan backend. */
enum class FolderColor { Lime, Pink, Lavender, Yellow }

/** Satu folder mata kuliah, mis. "Kalkulus 1". */
data class Subject(
    val id: Int,
    val name: String,
    val color: FolderColor,
    // ---- bagikan folder (fitur #15) ----
    val role: String = "owner", // peranmu: owner | editor (bisa menambah) | viewer (bisa lihat)
    val memberCount: Int = 1,
    val inviteCode: String? = null, // hanya terisi untuk pemilik
    val shareRole: String = "editor",
) {
    val isOwner: Boolean
        get() = role == "owner"
    val canWrite: Boolean
        get() = role == "owner" || role == "editor"
}

/** Satu anggota folder. */
data class Member(val userId: Int, val name: String, val role: String)
