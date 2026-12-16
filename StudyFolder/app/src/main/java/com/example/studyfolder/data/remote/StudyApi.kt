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

    @POST("notes")
    suspend fun createNote(@Body body: CreateNoteRequest): NoteDto

    @PATCH("notes/{id}")
    suspend fun updateNote(@Path("id") id: Int, @Body body: UpdateNoteRequest): NoteDto

    @DELETE("notes/{id}")
    suspend fun deleteNote(@Path("id") id: Int): Response<Unit>

    // ---------- Foto (Michelle) ----------
    // BELUM DIAJARKAN: @Multipart untuk mengirim file
    @Multipart
    @POST("tasks/{id}/photos")
    suspend fun uploadPhotos(@Path("id") taskId: Int, @Part photos: List<MultipartBody.Part>): List<PhotoDto>

    @DELETE("photos/{id}")
    suspend fun deletePhoto(@Path("id") id: Int): Response<Unit>
}
