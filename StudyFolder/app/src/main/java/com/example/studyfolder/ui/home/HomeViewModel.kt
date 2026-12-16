package com.example.studyfolder.ui.home

import androidx.lifecycle.ViewModel
import com.example.studyfolder.data.SampleData
import com.example.studyfolder.data.model.Task
import java.time.LocalDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** ViewModel Beranda: checklist deadline (fitur #5, Angel). */
class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // Sementara tugas diambil dari SampleData.
    // Setelah branch callista digabung, ganti dengan StudyRepository.tasks dan StudyRepository.setTaskDone().
    private var tasks: List<Task> = SampleData.tasks()

    init {
        refresh()
    }

    /** Centang atau batal centang satu tugas. */
    fun toggleDone(taskId: Int) {
        tasks = tasks.map { task ->
            if (task.id == taskId) task.copy(isDone = !task.isDone) else task
        }
        refresh()
    }

    private fun refresh() {
        val now = LocalDateTime.now()
        val items = tasks.map { it.toItemUi(SampleData.subjects) }
        val dueToday = items.filter { it.deadline.toLocalDate() == now.toLocalDate() }
        _uiState.value = _uiState.value.copy(
            targetDone = dueToday.count { it.isDone },
            targetTotal = dueToday.size,
            sections = groupByDeadline(items, now),
        )
    }
}
