package com.example.intelliclass

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class TeacherAddResultActivity : AppCompatActivity() {

    private lateinit var spStudent: Spinner
    private lateinit var spExam: Spinner
    private lateinit var spSubject: Spinner
    private lateinit var etMarks: EditText
    private lateinit var btnSubmit: Button

    private val firestore by lazy { FirebaseFirestore.getInstance() }
    private val auth by lazy { FirebaseAuth.getInstance() }

    private val studentUidByDisplay = mutableMapOf<String, String>()
    private var teacherSubjects: List<String> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_add_result)

        spStudent = findViewById(R.id.spStudent)
        spExam = findViewById(R.id.spExam)
        spSubject = findViewById(R.id.spSubject)
        etMarks = findViewById(R.id.etMarks)
        btnSubmit = findViewById(R.id.btnSubmit)

        // fixed list of exams
        spExam.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, Constants.EXAMS).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        loadTeacherSubjects()
        loadStudents()

        btnSubmit.setOnClickListener { submit() }
    }

    private fun loadTeacherSubjects() {
        val uid = auth.uid ?: return
        firestore.collection("users").document(uid).get()
            .addOnSuccessListener { snap ->
                // Limit subject spinner to teacher’s subjects ∩ fixed SUBJECTS
                val subs = (snap.get("subjects") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                teacherSubjects = Constants.SUBJECTS.filter { subs.contains(it) }
                if (teacherSubjects.isEmpty()) {
                    Toast.makeText(this, "No subjects set for your account", Toast.LENGTH_LONG).show()
                }
                spSubject.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, teacherSubjects).apply {
                    setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load your subjects: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun loadStudents() {
        firestore.collection("users").whereEqualTo("role", "student").get()
            .addOnSuccessListener { qs ->
                val items = qs.documents.map { d ->
                    val name = d.getString("name") ?: "Student"
                    val display = "$name (${d.id.take(6)})"
                    studentUidByDisplay[display] = d.id
                    display
                }.sorted()
                spStudent.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, items).apply {
                    setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load students: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun submit() {
        val display = spStudent.selectedItem?.toString() ?: return
        val studentUid = studentUidByDisplay[display] ?: return
        val examUi = spExam.selectedItem?.toString() ?: return
        val subject = spSubject.selectedItem?.toString() ?: return
        val marks = etMarks.text.toString().trim().toIntOrNull()

        if (marks == null || marks < 0) {
            Toast.makeText(this, "Enter valid marks", Toast.LENGTH_SHORT).show()
            return
        }

        val examId = Constants.examId(examUi)
        val teacherId = auth.uid ?: ""

        // Read existing subjects array, update/insert one subject, then write back.
        val docRef = firestore.collection("users").document(studentUid)
            .collection("results").document(examId)

        firestore.runTransaction { tx ->
            val snap = tx.get(docRef)
            val subjects = (snap.get("subjects") as? List<Map<String, Any>>)?.toMutableList() ?: mutableListOf()

            // Replace if subject exists, else add
            var replaced = false
            for (i in subjects.indices) {
                val sName = subjects[i]["subjectName"] as? String
                if (sName == subject) {
                    subjects[i] = mapOf(
                        "subjectName" to subject,
                        "marks" to marks,
                        "pass" to (marks >= 35),
                        "teacherId" to teacherId
                    )
                    replaced = true
                    break
                }
            }
            if (!replaced) {
                subjects.add(
                    mapOf(
                        "subjectName" to subject,
                        "marks" to marks,
                        "pass" to (marks >= 35),
                        "teacherId" to teacherId
                    )
                )
            }

            val payload = hashMapOf(
                "examName" to examUi,
                "subjects" to subjects
            )
            tx.set(docRef, payload) // overwrite with new subjects array
        }.addOnSuccessListener {
            Toast.makeText(this, "Saved ✅", Toast.LENGTH_SHORT).show()
            etMarks.text.clear()
        }.addOnFailureListener {
            Toast.makeText(this, "Failed: ${it.message}", Toast.LENGTH_LONG).show()
        }
    }
}
