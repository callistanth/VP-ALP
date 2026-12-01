package com.example.studyfolder.data.model

enum class FolderColor { Lime, Pink, Lavender, Yellow }

data class Subject(
    val id: Int,
    val name: String,
    val color: FolderColor,
)