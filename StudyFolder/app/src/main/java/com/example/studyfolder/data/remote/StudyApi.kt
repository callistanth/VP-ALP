package com.example.studyfolder.data.remote

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

/** Daftar endpoint backend (Retrofit, Week 7). */
interface StudyApi {
    // ---------- Login (Angel) ----------
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponseDto

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthResponseDto

    // ---------- Bagikan folder (Callista) ----------
    @POST("subjects/{id}/share")
    suspend fun createInvite(@Path("id") id: Int, @Body body: ShareRequest): SubjectDto

    @DELETE("subjects/{id}/share")
    suspend fun removeInvite(@Path("id") id: Int): SubjectDto

    @POST("subjects/join")
    suspend fun joinFolder(@Body body: JoinRequest): SubjectDto

    @GET("subjects/{id}/members")
    suspend fun getMembers(@Path("id") id: Int): List<MemberDto>

    @DELETE("subjects/{id}/members/me")
    suspend fun leaveFolder(@Path("id") id: Int): Response<Unit>

    // ---------- Folder (Callista) ----------
    @GET("subjects")
    suspend fun getSubjects(): List<SubjectDto>

    @POST("subjects")
    suspend fun createSubject(@Body body: CreateSubjectRequest): SubjectDto

    @PATCH("subjects/{id}")
    suspend fun updateSubject(@Path("id") id: Int, @Body body: UpdateSubjectRequest): SubjectDto

    @DELETE("subjects/{id}")
    suspend fun deleteSubject(@Path("id") id: Int): Response<Unit> // 204, tanpa body

    // ---------- Tugas (Angel) ----------
    @GET("tasks")
    suspend fun getTasks(): List<TaskDto>

    @GET("tasks/{id}")
    suspend fun getTask(@Path("id") id: Int): TaskDto

    @POST("tasks")
    suspend fun createTask(@Body body: CreateTaskRequest): TaskDto

    @PATCH("tasks/{id}")
    suspend fun updateTask(@Path("id") id: Int, @Body body: UpdateTaskRequest): TaskDto

    @DELETE("tasks/{id}")
    suspend fun deleteTask(@Path("id") id: Int): Response<Unit>

    // ---------- Catatan (Michelle) ----------
    @GET("notes")
    suspend fun getNotes(): List<NoteDto>

    @GET("notes/{id}")
    suspend fun getNote(@Path("id") id: Int): NoteDto

    @POST("notes")
    suspend fun createNote(@Body body: CreateNoteRequest): NoteDto

    @PATCH("notes/{id}")
    suspend fun updateNote(@Path("id") id: Int, @Body body: UpdateNoteRequest): NoteDto

    @DELETE("notes/{id}")
    suspend fun deleteNote(@Path("id") id: Int): Response<Unit>

    // ---------- Hari buka aplikasi (Angel) ----------
    @GET("activity")
    suspend fun getActivity(): List<String>

    @POST("activity")
    suspend fun markActivity(@Body body: ActivityRequest): List<String>

    // ---------- Foto (Michelle) ----------
    // BELUM DIAJARKAN: @Multipart untuk mengirim file
    @Multipart
    @POST("tasks/{id}/photos")
    suspend fun uploadPhotos(@Path("id") taskId: Int, @Part photos: List<MultipartBody.Part>): List<PhotoDto>

    @Multipart
    @POST("notes/{id}/photos")
    suspend fun uploadNotePhotos(@Path("id") noteId: Int, @Part photos: List<MultipartBody.Part>): List<PhotoDto>

    // "Foto saja": langsung disimpan ke folder
    @Multipart
    @POST("subjects/{id}/photos")
    suspend fun uploadFolderPhotos(@Path("id") subjectId: Int, @Part photos: List<MultipartBody.Part>): List<PhotoDto>

    // Semua foto di satu folder (tab Foto, Callista)
    @GET("subjects/{id}/photos")
    suspend fun getFolderPhotos(@Path("id") subjectId: Int): List<PhotoDto>

    @DELETE("photos/{id}")
    suspend fun deletePhoto(@Path("id") id: Int): Response<Unit>
}
