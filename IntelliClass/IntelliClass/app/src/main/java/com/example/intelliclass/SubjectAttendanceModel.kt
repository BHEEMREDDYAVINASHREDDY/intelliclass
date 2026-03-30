package com.example.intelliclass

data class SubjectAttendanceModel(
    val subjectName: String = "",
    val percentage: Int = 0,
    val present: Int = 0,
    val total: Int = 0
)
