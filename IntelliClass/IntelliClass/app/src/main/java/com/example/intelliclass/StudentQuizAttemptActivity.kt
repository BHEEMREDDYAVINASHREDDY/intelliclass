package com.example.intelliclass

import android.os.Bundle
import android.text.Spanned
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class StudentQuizAttemptActivity : AppCompatActivity() {

    private lateinit var firestore: FirebaseFirestore

    private lateinit var tvQuestion: TextView
    private lateinit var radioGroup: RadioGroup
    private lateinit var optionA: RadioButton
    private lateinit var optionB: RadioButton
    private lateinit var optionC: RadioButton
    private lateinit var optionD: RadioButton
    private lateinit var btnNext: Button
    private lateinit var tvQuizComplete: TextView
    private lateinit var tvScoreBadge: TextView

    private val quizList = mutableListOf<QuestionModel>()
    private var questionIndex = 0
    private var correctAnswers = 0

    private lateinit var quizId: String
    private lateinit var standard: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_quiz_attempt)

        firestore = FirebaseFirestore.getInstance()

        tvQuestion = findViewById(R.id.tvQuestion)
        radioGroup = findViewById(R.id.radioGroup)
        optionA = findViewById(R.id.optionA)
        optionB = findViewById(R.id.optionB)
        optionC = findViewById(R.id.optionC)
        optionD = findViewById(R.id.optionD)
        btnNext = findViewById(R.id.btnNext)
        tvQuizComplete = findViewById(R.id.tvQuizComplete)
        tvScoreBadge = findViewById(R.id.tvScoreBadge)

        quizId = intent.getStringExtra("QUIZ_ID") ?: ""
        standard = intent.getStringExtra("STANDARD") ?: ""

        if (quizId.isEmpty() || standard.isEmpty()) { finish(); return }

        loadQuizQuestions()

        btnNext.setOnClickListener {
            if (questionIndex < quizList.size) checkAnswer()
            questionIndex++
            if (questionIndex < quizList.size) loadQuestion() else showQuizCompletion()
        }
    }

    private fun loadQuizQuestions() {
        firestore.collection("quizzes").document(standard)
            .collection("quizList").document(quizId)
            .get()
            .addOnSuccessListener { doc ->
                val arr = doc.get("questions") as? List<Map<String, Any>> ?: emptyList()
                quizList.clear()
                arr.forEach { m ->
                    quizList.add(
                        QuestionModel(
                            question = (m["question"] ?: "").toString(),
                            optiona  = (m["optiona"]  ?: "").toString(),
                            optionb  = (m["optionb"]  ?: "").toString(),
                            optionc  = (m["optionc"]  ?: "").toString(),
                            optiond  = (m["optiond"]  ?: "").toString(),
                            answer   = (m["answer"]   ?: "").toString()
                        )
                    )
                }
                if (quizList.isEmpty()) { Toast.makeText(this,"No questions found",Toast.LENGTH_SHORT).show(); finish(); return@addOnSuccessListener }
                questionIndex = 0
                correctAnswers = 0
                loadQuestion()
            }
            .addOnFailureListener { Toast.makeText(this, "Failed to load quiz", Toast.LENGTH_SHORT).show() }
    }

    private fun loadQuestion() {
        val q = quizList[questionIndex]
        val formatted: Spanned = QuestionFormatter.renderQuestion(q.question)
        tvQuestion.text = formatted

        optionA.text = QuestionFormatter.renderInline(q.optiona)
        optionB.text = QuestionFormatter.renderInline(q.optionb)
        optionC.text = QuestionFormatter.renderInline(q.optionc)
        optionD.text = QuestionFormatter.renderInline(q.optiond)

        radioGroup.clearCheck()
        btnNext.text = if (questionIndex == quizList.lastIndex) "Submit" else "Next"
    }

    private fun checkAnswer() {
        val id = radioGroup.checkedRadioButtonId
        if (id == -1) return
        val selected = when(findViewById<RadioButton>(id)) {
            optionA -> "A"
            optionB -> "B"
            optionC -> "C"
            optionD -> "D"
            else -> ""
        }
        if (selected == quizList[questionIndex].answer) correctAnswers++
    }

    private fun showQuizCompletion() {
        tvQuestion.visibility = View.GONE
        radioGroup.visibility = View.GONE

        tvQuizComplete.visibility = View.VISIBLE
        tvScoreBadge.visibility = View.VISIBLE

        tvQuizComplete.text = "🎉 Quiz Completed"
        tvScoreBadge.text = "$correctAnswers / ${quizList.size}"

        btnNext.text = "Finish"
        btnNext.setOnClickListener { finish() }
    }
}
