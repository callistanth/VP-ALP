package com.example.studyfolder.data

import com.example.studyfolder.data.remote.toMember
import com.example.studyfolder.data.remote.JoinRequest
import com.example.studyfolder.data.remote.ShareRequest
import com.example.studyfolder.data.model.Member
import com.example.studyfolder.data.remote.toFolderPhoto
import com.example.studyfolder.data.model.FolderPhoto
import com.example.studyfolder.data.remote.ActivityRequest
import java.time.LocalDate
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

    // Hari-hari saat aplikasi dibuka, untuk streak (Angel)
    private val _openDays = MutableStateFlow<List<LocalDate>>(emptyList())
    val openDays: StateFlow<List<LocalDate>> = _openDays.asStateFlow()

    /**
     * [READ] Ambil ulang semua data akun yang sedang login dari server.
     * Alur: GET /subjects, /tasks, /notes, /activity -> hasilnya disimpan ke StateFlow
     * -> semua ViewModel yang melakukan collect (Folder, Beranda, Catatan, Progres) ikut ter-update.
     */
    suspend fun refresh(): Result<Unit> = safeCall {
        _subjects.value = api.getSubjects().map { it.toSubject() }
        _tasks.value = api.getTasks().map { it.toTask() }
        _notes.value = api.getNotes().map { it.toNote() }
        // digabung dengan yang sudah ada, supaya hari ini (dari markOpenedToday) tidak hilang
        _openDays.value = (api.getActivity().map { LocalDate.parse(it) } + _openDays.value).distinct()
    }

    /**
     * [CREATE] Streak: catat bahwa aplikasi dibuka hari ini (tanggal di HP).
     * Dipanggil HomeViewModel saat Beranda dibuka.
     * POST /activity { date } -> backend upsert (tidak dobel) -> membalas semua tanggal -> disimpan ke openDays.
     */
    suspend fun markOpenedToday(): Result<Unit> = safeCall {
        _openDays.value = api.markActivity(ActivityRequest(LocalDate.now().toString())).map { LocalDate.parse(it) }
    }

    // ---------- Folder ----------

    /**
     * [CREATE] Folder baru (fitur #1, Callista).
     * 1. POST /subjects { name, color }. Backend menjadikan user ini owner folder.
     * 2. Folder dari server (sudah punya id) ditambahkan ke _subjects.
     * 3. FolderViewModel melakukan collect pada subjects -> kartu folder baru langsung muncul.
     */
    suspend fun addSubject(name: String, color: FolderColor): Result<Subject> = safeCall {
        val subject = api.createSubject(CreateSubjectRequest(name.trim(), color.name)).toSubject()
        _subjects.value = _subjects.value + subject
        subject
    }

    /**
     * [UPDATE] Ganti nama dan warna folder.
     * PATCH /subjects/:id (hanya owner, selain itu server membalas 403).
     * Folder lama di daftar diganti dengan versi baru dari server.
     */
    suspend fun renameSubject(id: Int, newName: String, newColor: FolderColor): Result<Subject> = safeCall {
        val updated = api.updateSubject(id, UpdateSubjectRequest(newName.trim(), newColor.name)).toSubject()
        _subjects.value = _subjects.value.map { if (it.id == id) updated else it }
        updated
    }

    /**
     * [DELETE] Hapus folder (hanya owner).
     * DELETE /subjects/:id -> backend ikut menghapus tugas, catatan, dan foto di dalamnya (onDelete Cascade).
     * Di HP: folder, tugas, dan catatan dengan subjectId itu dibuang dari StateFlow.
     */
    suspend fun deleteSubject(id: Int): Result<Unit> = safeCall {
        api.deleteSubject(id).orThrow()
        _subjects.value = _subjects.value.filter { it.id != id }
        _tasks.value = _tasks.value.filter { it.subjectId != id }
        _notes.value = _notes.value.filter { it.subjectId != id }
    }

    // ---------- Tugas ----------

    /**
     * [READ] Ambil satu tugas terbaru dari server (dipakai Detail tugas).
     * GET /tasks/:id -> replaceTask: ganti yang lama, atau tambah kalau belum ada.
     */
    suspend fun loadTask(id: Int): Result<Task> = safeCall {
        val task = api.getTask(id).toTask()
        replaceTask(task)
        task
    }

    /**
     * [CREATE] Tugas baru dari form Tugas baru (Michelle).
     * 1. POST /tasks { subjectId, title, deadline, note }.
     * 2. Kalau ada foto: POST /tasks/:id/photos (multipart).
     * 3. GET /tasks/:id lagi supaya daftar fotonya ikut.
     * 4. Ditambahkan ke _tasks -> Beranda dan isi folder ikut ter-update.
     */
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

    /**
     * [UPDATE] Checklist deadline (Angel).
     * PATCH /tasks/:id { isDone }. Backend mengisi doneAt saat dicentang dan mengosongkannya saat dibatalkan
     * (doneAt dipakai untuk streak dan XP).
     */
    suspend fun setTaskDone(id: Int, isDone: Boolean): Result<Task> = safeCall {
        val updated = api.updateTask(id, UpdateTaskRequest(isDone = isDone)).toTask()
        replaceTask(updated)
        updated
    }

    /**
     * [UPDATE] Simpan id acara kalender HP ke tugas (PATCH /tasks/:id { calendarEventId }).
     * Gunanya: tugas ini tidak dimasukkan dua kali ke kalender, dan acaranya bisa dihapus nanti.
     */
    suspend fun setCalendarEventId(id: Int, eventId: Long): Result<Task> = safeCall {
        val updated = api.updateTask(id, UpdateTaskRequest(calendarEventId = eventId.toString())).toTask()
        replaceTask(updated)
        updated
    }

    /**
     * [DELETE] Hapus tugas: DELETE /tasks/:id (backend juga menghapus file fotonya), lalu buang dari _tasks.
     */
    suspend fun deleteTask(id: Int): Result<Unit> = safeCall {
        api.deleteTask(id).orThrow()
        _tasks.value = _tasks.value.filter { it.id != id }
    }

    /**
     * [DELETE] Hapus satu foto tugas: DELETE /photos/:id, lalu ambil ulang tugasnya supaya daftar foto benar.
     */
    suspend fun deletePhoto(taskId: Int, photoId: Int): Result<Task> = safeCall {
        api.deletePhoto(photoId).orThrow()
        val task = api.getTask(taskId).toTask()
        replaceTask(task)
        task
    }

    // ---------- Catatan (Michelle) ----------

    /**
     * [CREATE] Catatan baru (fitur #14, Michelle).
     * 1. POST /notes { subjectId, title, content }.
     * 2. Kalau dibuat lewat kamera (photoFiles tidak kosong): POST /notes/:id/photos, lalu GET /notes/:id.
     * 3. Catatan ditaruh paling atas di _notes -> daftar Catatan ikut ter-update lewat collect.
     */
    suspend fun addNote(subjectId: Int, title: String, content: String, photoFiles: List<File> = emptyList()): Result<Note> = safeCall {
        var note = api.createNote(CreateNoteRequest(subjectId, title.trim(), content)).toNote()
        if (photoFiles.isNotEmpty()) {
            api.uploadNotePhotos(note.id, photoFiles.map { it.toPart() })
            note = api.getNote(note.id).toNote() // ambil ulang supaya fotonya ikut
        }
        _notes.value = listOf(note) + _notes.value
        note
    }

    // ---------- Foto di folder ----------

    /**
     * [CREATE] "Foto saja" dari kamera: POST /subjects/:id/photos.
     * Tidak disimpan di StateFlow; tab Foto mengambilnya lewat getFolderPhotos().
     */
    suspend fun savePhotosToFolder(subjectId: Int, photoFiles: List<File>): Result<Unit> = safeCall {
        api.uploadFolderPhotos(subjectId, photoFiles.map { it.toPart() })
    }

    /**
     * [READ] Tab Foto: GET /subjects/:id/photos -> foto saja + foto tugas + foto catatan di folder itu.
     */
    suspend fun getFolderPhotos(subjectId: Int): Result<List<FolderPhoto>> = safeCall {
        api.getFolderPhotos(subjectId).map { it.toFolderPhoto() }
    }

    /**
     * [DELETE] Hapus foto dari tab Foto: DELETE /photos/:id.
     * Tugas dan catatan diambil ulang supaya jumlah fotonya benar.
     */
    suspend fun deleteFolderPhoto(photoId: Int): Result<Unit> = safeCall {
        api.deletePhoto(photoId).orThrow()
        _tasks.value = api.getTasks().map { it.toTask() }
        _notes.value = api.getNotes().map { it.toNote() }
    }

    /**
     * [UPDATE] Ubah catatan: PATCH /notes/:id { subjectId, title, content }.
     * Catatan yang baru diubah dipindah ke paling atas.
     */
    suspend fun updateNote(id: Int, subjectId: Int, title: String, content: String): Result<Note> = safeCall {
        val updated = api.updateNote(id, UpdateNoteRequest(subjectId, title.trim(), content)).toNote()
        // Catatan yang baru diubah pindah ke paling atas
        _notes.value = listOf(updated) + _notes.value.filter { it.id != id }
        updated
    }

    /**
     * [DELETE] Hapus catatan: DELETE /notes/:id, lalu buang dari _notes.
     */
    suspend fun deleteNote(id: Int): Result<Unit> = safeCall {
        api.deleteNote(id).orThrow()
        _notes.value = _notes.value.filter { it.id != id }
    }

    // ---------- Bagikan folder (fitur #15, Callista) ----------

    /**
     * [UPDATE] Bagikan folder: buat kode undangan (hanya owner).
     * POST /subjects/:id/share { role }. Backend membuat kode acak 6 karakter, menyimpannya di folder,
     * lalu membalas folder yang sudah punya inviteCode.
     * role: "viewer" = Bisa lihat, "editor" = Bisa menambah.
     */
    suspend fun createInvite(subjectId: Int, role: String): Result<Subject> = safeCall {
        val updated = api.createInvite(subjectId, ShareRequest(role)).toSubject()
        _subjects.value = _subjects.value.map { if (it.id == subjectId) updated else it }
        updated
    }

    /**
     * [UPDATE] Matikan kode undangan: DELETE /subjects/:id/share.
     * Teman yang sudah gabung tetap anggota; kodenya saja yang tidak bisa dipakai lagi.
     */
    suspend fun removeInvite(subjectId: Int): Result<Subject> = safeCall {
        val updated = api.removeInvite(subjectId).toSubject()
        _subjects.value = _subjects.value.map { if (it.id == subjectId) updated else it }
        updated
    }

    /**
     * [CREATE] Gabung ke folder teman pakai kode.
     * 1. Kode dirapikan: tanpa spasi, huruf besar.
     * 2. POST /subjects/join { code } -> backend menambah user sebagai anggota dengan peran dari kode itu.
     * 3. Folder, tugas, dan catatan diambil ulang supaya isi folder teman ikut muncul.
     */
    suspend fun joinFolder(code: String): Result<Subject> = safeCall {
        val joined = api.joinFolder(JoinRequest(code.trim().uppercase())).toSubject()
        _subjects.value = api.getSubjects().map { it.toSubject() }
        _tasks.value = api.getTasks().map { it.toTask() }
        _notes.value = api.getNotes().map { it.toNote() }
        joined
    }

    /**
     * [READ] Daftar anggota folder: GET /subjects/:id/members.
     */
    suspend fun getMembers(subjectId: Int): Result<List<Member>> = safeCall {
        api.getMembers(subjectId).map { it.toMember() }
    }

    /**
     * [DELETE] Keluar dari folder teman: DELETE /subjects/:id/members/me (owner tidak bisa keluar).
     * Folder, tugas, dan catatannya dibuang dari HP ini.
     */
    suspend fun leaveFolder(subjectId: Int): Result<Unit> = safeCall {
        api.leaveFolder(subjectId).orThrow()
        _subjects.value = _subjects.value.filter { it.id != subjectId }
        _tasks.value = _tasks.value.filter { it.subjectId != subjectId }
        _notes.value = _notes.value.filter { it.subjectId != subjectId }
    }

    /**
     * LOGOUT: kosongkan semua StateFlow supaya data akun lama tidak terlihat oleh akun berikutnya.
     */
    fun clear() {
        _subjects.value = emptyList()
        _tasks.value = emptyList()
        _notes.value = emptyList()
        _openDays.value = emptyList()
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

    /**
     * Pola safeCall (Week 7): ubah error jadi Result.failure dengan pesan yang mudah dibaca.
     * - IOException  -> server tidak bisa dihubungi (backend mati / adb reverse belum jalan).
     * - 401 -> token habis -> AuthRepository.onUnauthorized() logout otomatis.
     * - 403 -> peran "Bisa lihat" mencoba mengubah isi folder.
     * - 404 -> data tidak ada, atau user bukan anggota folder itu.
     * CancellationException dilempar lagi supaya coroutine tetap bisa dibatalkan.
     */
    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e // jangan ditelan, supaya coroutine bisa dibatalkan
        } catch (e: IOException) {
            Result.failure(Exception("Tidak bisa terhubung ke server. Pastikan backend sudah jalan."))
        } catch (e: HttpException) {
            val message = when (e.code()) {
                401 -> {
                    AuthRepository.onUnauthorized() // token habis -> kembali ke layar Masuk
                    "Sesi login habis. Silakan masuk lagi."
                }
                403 -> "Kamu hanya bisa melihat folder ini."
                404 -> "Data tidak ditemukan."
                else -> "Server menolak permintaan (kode ${e.code()})."
            }
            Result.failure(Exception(message))
        } catch (e: SerializationException) {
            Result.failure(Exception("Format data dari server tidak sesuai."))
        }
    }
}
