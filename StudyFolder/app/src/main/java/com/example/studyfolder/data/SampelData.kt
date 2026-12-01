package com.example.studyfolder.data

import com.example.studyfolder.data.model.FolderColor
import com.example.studyfolder.data.model.Subject
import com.example.studyfolder.data.model.Task
import java.time.LocalDateTime

object SampleData {
    val subjects = listOf(
        Subject(1, "Kalkulus 1", FolderColor.Lime),
        Subject(2, "Basis Data", FolderColor.Pink),
        Subject(3, "Pemrograman Mobile", FolderColor.Lavender),
        Subject(4, "Bahasa Inggris", FolderColor.Yellow),
    )

    fun tasks(now: LocalDateTime = LocalDateTime.now()): List<Task> = listOf(
        Task(
            1,
            2,
            "Laporan Praktikum ERD",
            now.minusHours(5),
            listOf("erd1.jpg", "erd2.jpg", "erd3.jpg")
        ),
        Task(
            2,
            1,
            "Latihan Integral Bab 3",
            now.withHour(23).withMinute(59),
            listOf("integral.jpg")
        ),
        Task(3, 4, "Essay Opinion Writing", now.plusDays(1).withHour(21).withMinute(0)),
        Task(
            4,
            3,
            "UI Mockup Aplikasi",
            now.plusDays(3).withHour(10).withMinute(0),
            listOf("mockup1.jpg", "mockup2.jpg")
        ),
        Task(5, 4, "Vocab Unit 5", now.plusDays(9).withHour(8).withMinute(0), listOf("vocab.jpg")),
        Task(6, 1, "Kuis Limit", now.minusDays(2), isDone = true),
    )
}