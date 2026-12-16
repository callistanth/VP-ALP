package com.example.studyfolder.ui.home

import java.time.DayOfWeek
import java.time.LocalDateTime

/** Kelompok di checklist Beranda, urut dari atas ke bawah (fitur #5). */
enum class DeadlineGroup(val title: String) {
    Late("Terlambat"),
    Today("Hari ini"),
    ThisWeek("Minggu ini"),
    Later("Nanti"),
    Done("Selesai"),
}

/** Tentukan kelompok sebuah tugas. "Minggu ini" = sampai hari Minggu di minggu yang sama. */
fun groupOf(task: TaskItemUi, now: LocalDateTime): DeadlineGroup {
    val today = now.toLocalDate()
    val sunday = today.with(DayOfWeek.SUNDAY)
    val date = task.deadline.toLocalDate()
    return when {
        task.isDone -> DeadlineGroup.Done
        task.deadline.isBefore(now) -> DeadlineGroup.Late
        date == today -> DeadlineGroup.Today
        !date.isAfter(sunday) -> DeadlineGroup.ThisWeek
        else -> DeadlineGroup.Later
    }
}

/** Urutkan dari deadline terdekat, lalu kelompokkan. Kelompok kosong tidak ditampilkan. */
fun groupByDeadline(tasks: List<TaskItemUi>, now: LocalDateTime): List<TaskSection> {
    val sorted = tasks.sortedBy { it.deadline }
    val sections = mutableListOf<TaskSection>()
    for (group in DeadlineGroup.entries) {
        val tasksInGroup = sorted.filter { groupOf(it, now) == group }
        if (tasksInGroup.isNotEmpty()) {
            sections.add(TaskSection(group.title, tasksInGroup))
        }
    }
    return sections
}
