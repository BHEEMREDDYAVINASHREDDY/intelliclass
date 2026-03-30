package com.example.intelliclass

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class TeacherCreateQuizActivity : AppCompatActivity() {

    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    private lateinit var spinnerStandard: Spinner
    private lateinit var spinnerSubject: Spinner
    private lateinit var etQuizTitle: EditText
    private lateinit var btnAddQuestion: Button
    private lateinit var btnPublish: Button
    private lateinit var recyclerView: androidx.recyclerview.widget.RecyclerView
    private lateinit var adapter: TeacherQuestionAdapter

    private val questionList = mutableListOf<QuestionModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_create_quiz)

        firestore = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        spinnerStandard = findViewById(R.id.spinnerStandard)
        spinnerSubject = findViewById(R.id.spinnerSubject)
        etQuizTitle = findViewById(R.id.etQuizTitle)
        btnAddQuestion = findViewById(R.id.btnAddQuestion)
        btnPublish = findViewById(R.id.btnPublish)
        recyclerView = findViewById(R.id.recyclerQuestions)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = TeacherQuestionAdapter(questionList) { index ->
            questionList.removeAt(index); adapter.notifyItemRemoved(index)
        }
        recyclerView.adapter = adapter

        loadTeacherData()
        btnAddQuestion.setOnClickListener { showAddDialog() }
        btnPublish.setOnClickListener { publishQuiz() }
    }

    private fun loadTeacherData() {
        val user = auth.currentUser ?: return
        firestore.collection("users").document(user.uid).get()
            .addOnSuccessListener { doc ->
                val standards = (doc.get("standards") as? List<*>)?.map { it.toString() } ?: listOf("Class 10")
                val subjects  = (doc.get("subjects")  as? List<*>)?.map { it.toString() } ?: listOf("Mathematics")
                spinnerStandard.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, standards)
                spinnerSubject.adapter  = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, subjects)
            }
    }

    private fun showAddDialog() {
        val view = layoutInflater.inflate(R.layout.dialog_add_question, null)
        val spCorrect = view.findViewById<Spinner>(R.id.spinnerCorrect)
        spCorrect.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("A","B","C","D"))

        AlertDialog.Builder(this).setView(view).setTitle("Add Question")
            .setPositiveButton("Add") { _, _ ->
                val q  = view.findViewById<EditText>(R.id.etQuestion).text.toString().trim()
                val a  = view.findViewById<EditText>(R.id.etOptionA).text.toString().trim()
                val b  = view.findViewById<EditText>(R.id.etOptionB).text.toString().trim()
                val c  = view.findViewById<EditText>(R.id.etOptionC).text.toString().trim()
                val d  = view.findViewById<EditText>(R.id.etOptionD).text.toString().trim()
                val ans= spCorrect.selectedItem.toString()

                if (q.isEmpty() || a.isEmpty() || b.isEmpty() || c.isEmpty() || d.isEmpty()) {
                    Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show(); return@setPositiveButton
                }
                // Store raw text; formatting happens on display
                questionList.add(QuestionModel(q, a, b, c, d, ans))
                adapter.notifyItemInserted(questionList.size - 1)
            }
            .setNegativeButton("Cancel", null).show()
    }

    private fun publishQuiz() {
        val title    = etQuizTitle.text.toString().ifBlank { "Untitled Quiz" }
        val standard = spinnerStandard.selectedItem?.toString() ?: ""
        val subject  = spinnerSubject.selectedItem?.toString() ?: ""

        if (questionList.isEmpty()) { Toast.makeText(this,"Add at least one question",Toast.LENGTH_SHORT).show(); return }

        val quizId = "quiz_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}"

        val quizDoc = hashMapOf(
            "id"        to quizId,
            "title"     to title,
            "subject"   to subject,
            "standard"  to standard,
            "createdBy" to (auth.currentUser?.uid ?: ""),
            "timestamp" to System.currentTimeMillis(),
            "questions" to questionList.map {
                mapOf(
                    "question" to it.question,
                    "optiona"  to it.optiona,
                    "optionb"  to it.optionb,
                    "optionc"  to it.optionc,
                    "optiond"  to it.optiond,
                    "answer"   to it.answer
                )
            }
        )

        firestore.collection("quizzes").document(standard)
            .collection("quizList").document(quizId)
            .set(quizDoc)
            .addOnSuccessListener {
                Toast.makeText(this, "✅ Published", Toast.LENGTH_LONG).show()
                questionList.clear(); adapter.notifyDataSetChanged(); etQuizTitle.setText("")
            }
            .addOnFailureListener { Toast.makeText(this, "❌ Failed: ${it.message}", Toast.LENGTH_SHORT).show() }
    }
}
