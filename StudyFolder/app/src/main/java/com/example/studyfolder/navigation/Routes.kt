package com.example.studyfolder.navigation

import kotlinx.serialization.Serializable

// Tab di bar navigasi bawah
@Serializable object HomeRoute
@Serializable object FolderRoute
@Serializable object NotesRoute
@Serializable object ProgressRoute

// Alur tambah tugas (nested graph): Kamera -> Tugas baru
@Serializable object AddTaskGraph
@Serializable object CameraRoute
@Serializable object NewTaskRoute

// 50%: layar yang butuh id (Callista). Route berupa data class supaya bisa membawa argumen (Week 6).
@Serializable data class FolderDetailRoute(val subjectId: Int)
@Serializable data class TaskDetailRoute(val taskId: Int)
