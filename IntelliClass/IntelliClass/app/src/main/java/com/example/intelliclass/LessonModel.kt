package com.example.intelliclass

data class LessonModel(
    val subjectName: String = "",
    val chapters: List<String> = emptyList(),
    val syllabusUrl: String? = null
)
