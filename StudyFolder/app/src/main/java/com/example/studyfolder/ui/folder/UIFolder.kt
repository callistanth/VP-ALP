package com.example.studyfolder.ui.folder

import com.example.studyfolder.data.model.FolderColor
import com.example.studyfolder.data.model.Subject
import com.example.studyfolder.data.model.Task
import com.example.studyfolder.ui.components.deadlineLabel
import java.time.LocalDateTime
import kotlin.collections.filter
import kotlin.collections.map

data class FolderItemUi(
    val id: Int,
    val name: String,
    val color: FolderColor,
    val taskCount: Int,
    val photoCount: Int,
    val progress: Float,
    val nextDeadline: String,
)

data class FolderUiState(
    val semesterLabel: String = "Semester Ganjil 2026/2027",
    val folders: List<FolderItemUi> = emptyList(),
)

fun buildFolderItems(subjects: List<Subject>, tasks: List<Task>, now: LocalDateTime): List<FolderItemUi> {
    return subjects.map { subject ->
        val subjectTasks = tasks.filter { it.subjectId == subject.id }
        val doneCount = subjectTasks.count { it.isDone }
        val nextTask = subjectTasks.filter { !it.isDone }.minByOrNull { it.deadline }
        FolderItemUi(
            id = subject.id,
            name = subject.name,
            color = subject.color,
            taskCount = subjectTasks.size,
            photoCount = subjectTasks.sumOf { it.photoPaths.size },
            progress = if (subjectTasks.isEmpty()) 0f else doneCount.toFloat() / subjectTasks.size,
            nextDeadline = if (nextTask == null) "Belum ada tugas" else deadlineLabel(nextTask.deadline, now),
        )
    }
}