package com.example.intelliclass

// ⚠️ Field names match Firestore keys exactly (all lowercase)
data class QuestionModel(
    var question: String = "",
    var optiona: String = "",
    var optionb: String = "",
    var optionc: String = "",
    var optiond: String = "",
    var answer: String = "" // "A", "B", "C", or "D"
)


