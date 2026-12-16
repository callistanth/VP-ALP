package com.example.studyfolder.data

import android.content.Context
import android.net.Uri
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

    /**
     * 50%: salin foto dari galeri ke folder aplikasi, supaya bisa di-upload sebagai File.
     * BELUM DIAJARKAN: contentResolver.openInputStream membaca isi file dari Uri galeri.
     * Mengembalikan path file baru, atau null kalau gagal.
     */
    fun copyFromGallery(context: Context, uri: Uri): String? {
        val target = newPhotoFile(context)
        val input = context.contentResolver.openInputStream(uri) ?: return null
        input.use { source ->
            target.outputStream().use { output -> source.copyTo(output) }
        }
        return target.absolutePath
    }

    fun delete(paths: List<String>) {
        for (path in paths) {
            File(path).delete()
        }
    }
}
