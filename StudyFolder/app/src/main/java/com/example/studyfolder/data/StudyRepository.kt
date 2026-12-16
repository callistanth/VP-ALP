package com.example.studyfolder.data

import com.example.studyfolder.data.model.FolderColor
import com.example.studyfolder.data.model.Note
import com.example.studyfolder.data.model.Subject
import com.example.studyfolder.data.model.Task
import com.example.studyfolder.data.remote.ApiClient
import com.example.studyfolder.data.remote.CreateNoteRequest
import com.example.studyfolder.data.remote.CreateSubjectRequest
import com.example.studyfolder.data.remote.CreateTaskRequest
import com.example.studyfolder.data.remote.StudyApi
import com.example.studyfolder.data.remote.UpdateNoteRequest
import com.example.studyfolder.data.remote.UpdateSubjectRequest
import com.example.studyfolder.data.remote.UpdateTaskRequest
import com.example.studyfolder.data.remote.toIsoString
import com.example.studyfolder.data.remote.toNote
import com.example.studyfolder.data.remote.toSubject
import com.example.studyfolder.data.remote.toTask
import java.io.File
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.SerializationException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.HttpException
import retrofit2.Response

/**
 * Sumber data tunggal untuk folder dan tugas (fitur #1 dan #8, Callista).
 * 20%: data di memori dari SampleData.
 * 50%: data diambil dari backend (Express + Prisma) lewat Retrofit.
 *      subjects dan tasks tetap StateFlow, jadi ViewModel yang sudah ada cukup diubah sedikit.
 *      Setiap fungsi mengembalikan Result: ViewModel tinggal pakai onSuccess / onFailure.
 */
object StudyRepository {

    private val api: StudyApi = ApiClient.api

    private val _subjects = MutableStateFlow<List<Subject>>(emptyList())
    val subjects: StateFlow<List<Subject>> = _subjects.asStateFlow()

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    // Catatan teks (fitur #14, Michelle)
    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _notes.asStateFlow()

    /** Ambil ulang semua folder dan tugas dari server. */
    suspend fun refresh(): Result<Unit> = safeCall {
        _subjects.value = api.getSubjects().map { it.toSubject() }
        _tasks.value = api.getTasks().map { it.toTask() }
        _notes.value = api.getNotes().map { it.toNote() }
    }

    // ---------- Folder ----------

    /** Tambah folder mata kuliah baru. */
    suspend fun addSubject(name: String, color: FolderColor): Result<Subject> = safeCall {
        val subject = api.createSubject(CreateSubjectRequest(name.trim(), color.name)).toSubject()
        _subjects.value = _subjects.value + subject
        subject
    }

    /** Ganti nama dan warna folder. */
    suspend fun renameSubject(id: Int, newName: String, newColor: FolderColor): Result<Subject> = safeCall {
        val updated = api.updateSubject(id, UpdateSubjectRequest(newName.trim(), newColor.name)).toSubject()
        _subjects.value = _subjects.value.map { if (it.id == id) updated else it }
        updated
    }

    /** Hapus folder beserta semua tugas di dalamnya (backend: onDelete Cascade). */
    suspend fun deleteSubject(id: Int): Result<Unit> = safeCall {
        api.deleteSubject(id).orThrow()
        _subjects.value = _subjects.value.filter { it.id != id }
        _tasks.value = _tasks.value.filter { it.subjectId != id }
        _notes.value = _notes.value.filter { it.subjectId != id }
    }

    // ---------- Tugas ----------

    /** Ambil satu tugas terbaru dari server (dipakai Detail tugas). */
    suspend fun loadTask(id: Int): Result<Task> = safeCall {
        val task = api.getTask(id).toTask()
        replaceTask(task)
        task
    }

    /** Simpan tugas baru lalu upload fotonya. Dipakai form Tugas baru (Michelle). */
    suspend fun addTask(task: Task, photoFiles: List<File>): Result<Task> = safeCall {
        val created = api.createTask(
            CreateTaskRequest(task.subjectId, task.title.trim(), task.deadline.toIsoString(), task.note),
        )
        if (photoFiles.isNotEmpty()) {
            api.uploadPhotos(created.id, photoFiles.map { it.toPart() })
        }
        val saved = api.getTask(created.id).toTask() // ambil ulang supaya daftar foto ikut
        _tasks.value = _tasks.value + saved
        saved
    }

    /** Tandai tugas selesai atau belum. Dipakai checklist Beranda (Angel). */
    suspend fun setTaskDone(id: Int, isDone: Boolean): Result<Task> = safeCall {
        val updated = api.updateTask(id, UpdateTaskRequest(isDone = isDone)).toTask()
        replaceTask(updated)
        updated
    }

    /** Simpan id acara kalender HP ke backend (Angel). */
    suspend fun setCalendarEventId(id: Int, eventId: Long): Result<Task> = safeCall {
        val updated = api.updateTask(id, UpdateTaskRequest(calendarEventId = eventId.toString())).toTask()
        replaceTask(updated)
        updated
    }

    suspend fun deleteTask(id: Int): Result<Unit> = safeCall {
        api.deleteTask(id).orThrow()
        _tasks.value = _tasks.value.filter { it.id != id }
    }

    /** Hapus satu foto dari tugas. */
    suspend fun deletePhoto(taskId: Int, photoId: Int): Result<Task> = safeCall {
        api.deletePhoto(photoId).orThrow()
        val task = api.getTask(taskId).toTask()
        replaceTask(task)
        task
    }

    // ---------- Catatan (Michelle) ----------

    suspend fun addNote(subjectId: Int, title: String, content: String): Result<Note> = safeCall {
        val note = api.createNote(CreateNoteRequest(subjectId, title.trim(), content)).toNote()
        _notes.value = listOf(note) + _notes.value
        note
    }

    suspend fun updateNote(id: Int, subjectId: Int, title: String, content: String): Result<Note> = safeCall {
        val updated = api.updateNote(id, UpdateNoteRequest(subjectId, title.trim(), content)).toNote()
        // Catatan yang baru diubah pindah ke paling atas
        _notes.value = listOf(updated) + _notes.value.filter { it.id != id }
        updated
    }

    suspend fun deleteNote(id: Int): Result<Unit> = safeCall {
        api.deleteNote(id).orThrow()
        _notes.value = _notes.value.filter { it.id != id }
    }

    // ---------- Helper ----------

    private fun replaceTask(task: Task) {
        val exists = _tasks.value.any { it.id == task.id }
        _tasks.value = if (exists) _tasks.value.map { if (it.id == task.id) task else it } else _tasks.value + task
    }

    /** BELUM DIAJARKAN: bungkus file jadi bagian form multipart dengan nama field "photos". */
    private fun File.toPart(): MultipartBody.Part =
        MultipartBody.Part.createFormData("photos", name, asRequestBody("image/jpeg".toMediaType()))

    /** Endpoint DELETE membalas 204 tanpa body. Kalau gagal, lempar HttpException seperti endpoint lain. */
    private fun Response<Unit>.orThrow() {
        if (!isSuccessful) throw HttpException(this)
    }

    /** Pola safeCall (Week 7): ubah exception jadi Result.failure dengan pesan yang mudah dibaca. */
    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e // jangan ditelan, supaya coroutine bisa dibatalkan
        } catch (e: IOException) {
            Result.failure(Exception("Tidak bisa terhubung ke server. Pastikan backend sudah jalan."))
        } catch (e: HttpException) {
            Result.failure(Exception("Server menolak permintaan (kode ${e.code()})."))
        } catch (e: SerializationException) {
            Result.failure(Exception("Format data dari server tidak sesuai."))
        }
    }
}
