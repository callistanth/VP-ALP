package com.example.studyfolder.ui.progress

import com.example.studyfolder.data.model.FolderColor
import com.example.studyfolder.data.model.Note
import com.example.studyfolder.data.model.Subject
import com.example.studyfolder.data.model.Task
import java.time.LocalDate

// Hitungan streak dan XP (fitur #16, #17, #18, Angel). Dipakai layar Progres dan Beranda.

const val XP_SAVE_TASK = 5 // menyimpan tugas
const val XP_WRITE_NOTE = 10 // menulis catatan
const val XP_DONE_ON_TIME = 20 // selesai sebelum deadline
const val XP_PER_LEVEL = 100

data class DayActivity(val date: LocalDate, val isActive: Boolean)

data class FolderProgress(val name: String, val color: FolderColor, val done: Int, val total: Int)

data class Badge(val title: String, val description: String, val unlocked: Boolean)

data class ProgressStats(
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val xp: Int = 0,
    val taskCount: Int = 0,
    val doneCount: Int = 0,
    val onTimeCount: Int = 0,
    val noteCount: Int = 0,
    val week: List<DayActivity> = emptyList(),
    val folders: List<FolderProgress> = emptyList(),
    val badges: List<Badge> = emptyList(),
) {
    val level: Int
        get() = xp / XP_PER_LEVEL + 1
    val xpInLevel: Int
        get() = xp % XP_PER_LEVEL
}

/**
 * Hari aktif = hari saat kamu membuka aplikasi, menyimpan tugas, mencentang tugas, atau menulis catatan.
 * Streak = jumlah hari aktif berturut-turut sampai hari ini.
 * Kalau hari ini belum aktif, streak dihitung sampai kemarin (belum putus sampai hari ini berakhir).
 */
fun calculateProgress(
    tasks: List<Task>,
    notes: List<Note>,
    subjects: List<Subject>,
    today: LocalDate,
    openDays: List<LocalDate> = emptyList(),
): ProgressStats {
    val activeDays = mutableSetOf<LocalDate>()
    activeDays.addAll(openDays) // membuka aplikasi sudah dihitung aktif
    for (task in tasks) {
        task.createdAt?.let { activeDays.add(it.toLocalDate()) }
        task.doneAt?.let { activeDays.add(it.toLocalDate()) }
    }
    for (note in notes) {
        activeDays.add(note.createdAt.toLocalDate())
    }

    // Streak saat ini
    var day = if (today in activeDays) today else today.minusDays(1)
    var streak = 0
    while (day in activeDays) {
        streak++
        day = day.minusDays(1)
    }

    // Rekor streak terpanjang
    var best = 0
    var run = 0
    var previous: LocalDate? = null
    for (date in activeDays.sorted()) {
        run = if (previous != null && date == previous.plusDays(1)) run + 1 else 1
        if (run > best) best = run
        previous = date
    }

    val doneTasks = tasks.filter { it.isDone }
    val onTime = doneTasks.count { task -> task.doneAt?.let { !it.isAfter(task.deadline) } ?: false }
    val xp = tasks.size * XP_SAVE_TASK + notes.size * XP_WRITE_NOTE + onTime * XP_DONE_ON_TIME

    // Strip 7 hari: 6 hari lalu sampai hari ini
    val week = (6 downTo 0).map { back ->
        val date = today.minusDays(back.toLong())
        DayActivity(date, date in activeDays)
    }

    val folders = subjects.map { subject ->
        val inFolder = tasks.filter { it.subjectId == subject.id }
        FolderProgress(subject.name, subject.color, inFolder.count { it.isDone }, inFolder.size)
    }

    val photoCount = tasks.sumOf { it.photoPaths.size }
    val badges = listOf(
        Badge("7 hari", "Streak 7 hari berturut-turut", best >= 7),
        Badge("Rajin foto", "Simpan 10 foto tugas", photoCount >= 10),
        Badge("Tepat waktu", "Selesaikan 5 tugas sebelum deadline", onTime >= 5),
        Badge("Pencatat", "Tulis 5 catatan", notes.size >= 5),
    )

    return ProgressStats(
        streak = streak,
        bestStreak = maxOf(best, streak),
        xp = xp,
        taskCount = tasks.size,
        doneCount = doneTasks.size,
        onTimeCount = onTime,
        noteCount = notes.size,
        week = week,
        folders = folders,
        badges = badges,
    )
}
