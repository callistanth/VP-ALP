package com.example.studyfolder.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.studyfolder.data.SampleData
import java.time.LocalDateTime

@Composable
fun HomeScreen() {
    val now = remember { LocalDateTime.now() }
    var doneIds by remember { mutableStateOf(setOf<Int>()) }

    val items = SampleData.tasks(now)
        .filter { !it.isDone }
        .sortedBy { it.deadline }
        .map { it.toItemUi(SampleData.subjects) }
        .map { it.copy(isDone = it.id in doneIds) }

    HomeContent(
        state = HomeUiState(
            targetDone = doneIds.size,
            targetTotal = items.size,
            sections = listOf(TaskSection("Deadline terdekat", items)),
        ),
        now = now,
        onToggleDone = { id ->
            doneIds = if (id in doneIds) doneIds - id else doneIds + id
        },
    )
}