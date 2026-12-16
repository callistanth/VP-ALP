package com.example.studyfolder.data.model

/** Warna folder mata kuliah, sesuai 4 warna maskot Foli. Nama enum = teks yang disimpan backend. */
enum class FolderColor { Lime, Pink, Lavender, Yellow }

/** Satu folder mata kuliah, mis. "Kalkulus 1". */
data class Subject(
    val id: Int,
    val name: String,
    val color: FolderColor,
)
