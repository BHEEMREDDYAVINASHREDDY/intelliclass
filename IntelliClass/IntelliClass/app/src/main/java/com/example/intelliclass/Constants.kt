package com.example.intelliclass

object Constants {
    // UI names shown to students/teachers
    val EXAMS = listOf("Unit Test 1", "Unit Test 2", "Mid Term", "Final Term")

    // Document IDs used in Firestore (no spaces)
    fun examId(uiName: String) = uiName.replace(" ", "")

    // Fixed subjects for the school
    val SUBJECTS = listOf(
        "English",
        "Mathematics",
        "Science",
        "Social Studies",
        "Computer Science"
    )
}
