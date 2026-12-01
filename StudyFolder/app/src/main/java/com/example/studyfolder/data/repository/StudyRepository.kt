package com.example.studyfolder.data.repository


import com.example.studyfolder.data.SampleData
import com.example.studyfolder.data.model.FolderColor
import com.example.studyfolder.data.model.Subject
import com.example.studyfolder.data.model.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Sumber data tunggal untuk folder dan tugas (fitur #1 dan #8, Callista).
 * Sementara data disimpan di memori, mulai dari SampleData.
 * Nanti bisa diganti mengambil data dari API (Retrofit, Week 7) tanpa mengubah ViewModel.
 */
object StudyRepository {
    private val _subjects = MutableStateFlow(SampleData.subjects)
    val subjects: StateFlow<List<Subject>> = _subjects.asStateFlow()

    private val _tasks = MutableStateFlow(SampleData.tasks())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    /** Tambah folder mata kuliah baru. */
    fun addSubject(name: String, color: FolderColor): Subject {
        val subject = Subject(
            id = nextId(_subjects.value.map { it.id }),
            name = name.trim(),
            color = color,
        )
        _subjects.value = _subjects.value + subject
        return subject
    }

    /** Ganti nama folder. */
    fun renameSubject(id: Int, newName: String) {
        _subjects.value = _subjects.value.map { subject ->
            if (subject.id == id) subject.copy(name = newName.trim()) else subject
        }
    }

    /** Hapus folder beserta semua tugas di dalamnya. */
    fun deleteSubject(id: Int) {
        _subjects.value = _subjects.value.filter { it.id != id }
        _tasks.value = _tasks.value.filter { it.subjectId != id }
    }

    /** Simpan tugas baru. Dipakai form Tugas baru (Michelle). */
    fun addTask(task: Task): Task {
        val saved = task.copy(id = nextId(_tasks.value.map { it.id }))
        _tasks.value = _tasks.value + saved
        return saved
    }

    /** Tandai tugas selesai atau belum. Dipakai checklist Beranda (Angel). */
    fun setTaskDone(id: Int, isDone: Boolean) {
        _tasks.value = _tasks.value.map { task ->
            if (task.id == id) task.copy(isDone = isDone) else task
        }
    }

    private fun nextId(ids: List<Int>): Int = (ids.maxOrNull() ?: 0) + 1
}