package com.example.studyfolder.ui.home

import com.example.studyfolder.ui.theme.Tangerine
import com.example.studyfolder.ui.theme.Sunny
import com.example.studyfolder.ui.theme.Lime
import com.example.studyfolder.ui.theme.Lavender
import com.example.studyfolder.ui.theme.Cherry
import androidx.compose.ui.graphics.Color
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
fun groupOf(task: TaskItemUi, now: LocalDateTime): DeadlineGroup = groupOf(task.deadline, task.isDone, now)

/** Versi umum: dipakai juga oleh Isi folder dan Detail tugas (model Task). */
fun groupOf(deadline: LocalDateTime, isDone: Boolean, now: LocalDateTime): DeadlineGroup {
    val today = now.toLocalDate()
    val sunday = today.with(DayOfWeek.SUNDAY)
    val date = deadline.toLocalDate()
    return when {
        isDone -> DeadlineGroup.Done
        deadline.isBefore(now) -> DeadlineGroup.Late
        date == today -> DeadlineGroup.Today
        !date.isAfter(sunday) -> DeadlineGroup.ThisWeek
        else -> DeadlineGroup.Later
    }
}

/** Warna kartu tugas sesuai urgensi (tema v2 Colorful + Cherry). */
fun DeadlineGroup.toColor(): Color = when (this) {
    DeadlineGroup.Late -> Cherry
    DeadlineGroup.Today -> Tangerine
    DeadlineGroup.ThisWeek -> Sunny
    DeadlineGroup.Later -> Lavender
    DeadlineGroup.Done -> Lime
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
