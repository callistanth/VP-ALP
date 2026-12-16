package com.example.studyfolder.data

import android.content.Context
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** Foto disimpan di penyimpanan internal aplikasi (bukan galeri HP), sesuai fitur #2. */
object PhotoStorage {

    fun newPhotoFile(context: Context): File {
        val folder = File(context.filesDir, "photos")
        folder.mkdirs()
        val stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"))
        return File(folder, "IMG_$stamp.jpg")
    }

    fun delete(paths: List<String>) {
        for (path in paths) {
            File(path).delete()
        }
    }
}
