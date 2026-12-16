package com.example.studyfolder.data

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.provider.CalendarContract
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.TimeZone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// BELUM DIAJARKAN: CalendarContract dan ContentResolver (cara aplikasi menulis ke kalender HP)

/**
 * Sinkron kalender (fitur #4, Angel).
 * Menulis acara deadline ke kalender HP, yang ikut tersinkron ke Google Calendar kalau ada akun Google di HP.
 * 20%: tambah acara.
 * 50%: ubah dan hapus acara (dipakai saat tugas dihapus), isi acara dibuat di satu fungsi.
 */
class DeviceCalendarSync(context: Context) {

    private val resolver = context.applicationContext.contentResolver

    /** Tambah acara deadline. Mengembalikan id acara, atau null kalau gagal atau belum ada izin. */
    suspend fun addDeadline(title: String, subjectName: String, deadline: LocalDateTime): Long? {
        // Kerja berat dipindah ke Dispatchers.IO (Week 7)
        return withContext(Dispatchers.IO) {
            try {
                val calendarId = findCalendarId()
                if (calendarId == null) {
                    null
                } else {
                    val values = eventValues(title, subjectName, deadline)
                    values.put(CalendarContract.Events.CALENDAR_ID, calendarId)
                    val uri = resolver.insert(CalendarContract.Events.CONTENT_URI, values)
                    uri?.lastPathSegment?.toLongOrNull()
                }
            } catch (e: SecurityException) {
                null // izin kalender belum diberikan
            }
        }
    }

    /** 50%: ubah judul/jam acara yang sudah ada. Mengembalikan true kalau berhasil. */
    suspend fun updateDeadline(eventId: Long, title: String, subjectName: String, deadline: LocalDateTime): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val uri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, eventId)
                resolver.update(uri, eventValues(title, subjectName, deadline), null, null) > 0
            } catch (e: SecurityException) {
                false
            }
        }
    }

    /** 50%: hapus acara, mis. saat tugasnya dihapus. Mengembalikan true kalau berhasil. */
    suspend fun deleteDeadline(eventId: Long): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val uri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, eventId)
                resolver.delete(uri, null, null) > 0
            } catch (e: SecurityException) {
                false
            }
        }
    }

    /** Isi acara: judul "[Mata kuliah] Judul tugas", mulai 30 menit sebelum deadline. */
    private fun eventValues(title: String, subjectName: String, deadline: LocalDateTime): ContentValues {
        val endMillis = deadline.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        return ContentValues().apply {
            put(CalendarContract.Events.TITLE, "[$subjectName] $title")
            put(CalendarContract.Events.DESCRIPTION, "Deadline dari StudyFolder")
            put(CalendarContract.Events.DTSTART, endMillis - 30 * 60 * 1000L)
            put(CalendarContract.Events.DTEND, endMillis)
            put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().id)
        }
    }

    /** Cari kalender utama yang bisa ditulis. Kalau tidak ada, pakai kalender pertama yang bisa ditulis. */
    private fun findCalendarId(): Long? {
        val projection = arrayOf(CalendarContract.Calendars._ID, CalendarContract.Calendars.IS_PRIMARY)
        val selection = "${CalendarContract.Calendars.VISIBLE} = 1 AND " +
            "${CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL} >= ${CalendarContract.Calendars.CAL_ACCESS_CONTRIBUTOR}"
        val cursor = resolver.query(CalendarContract.Calendars.CONTENT_URI, projection, selection, null, null)
            ?: return null
        var result: Long? = null
        cursor.use {
            while (it.moveToNext()) {
                val id = it.getLong(0)
                val isPrimary = it.getInt(1) == 1
                if (isPrimary) {
                    result = id
                    break
                }
                if (result == null) result = id
            }
        }
        return result
    }
}
