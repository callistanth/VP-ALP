package com.example.studyfolder.data.model

/** Satu foto di tab Foto isi folder. source = asal foto: "task", "note", atau "folder" (foto saja). */
data class FolderPhoto(
    val id: Int,
    val url: String, // URL lengkap, siap ditampilkan
    val source: String,
)
