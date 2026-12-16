package com.example.studyfolder.navigation

import kotlinx.serialization.Serializable

// Layar Masuk / Daftar (Angel)
@Serializable object LoginRoute

// Tab di bar navigasi bawah
@Serializable object HomeRoute
@Serializable object FolderRoute
@Serializable object NotesRoute
@Serializable object ProgressRoute

// Alur tambah tugas (nested graph): Kamera -> Tugas baru
@Serializable object AddTaskGraph
@Serializable object CameraRoute
@Serializable object NewTaskRoute
@Serializable object NewNoteFromCameraRoute // kamera -> Catatan
@Serializable object SavePhotosRoute // kamera -> Foto saja

// 50%: layar yang butuh id (Callista). Route berupa data class supaya bisa membawa argumen (Week 6).
@Serializable data class FolderDetailRoute(val subjectId: Int, val tab: Int = 0) // tab: 0 Tugas, 1 Catatan, 2 Foto
@Serializable data class TaskDetailRoute(val taskId: Int)

// Halaman tulis / ubah catatan (Michelle). noteId 0 = catatan baru, subjectId 0 = folder pertama
@Serializable data class NoteEditorRoute(val noteId: Int = 0, val subjectId: Int = 0)
