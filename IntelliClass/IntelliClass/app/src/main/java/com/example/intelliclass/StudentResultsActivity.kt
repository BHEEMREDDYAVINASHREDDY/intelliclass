package com.example.intelliclass

import android.os.Bundle
import android.view.View
import android.widget.ExpandableListView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class StudentResultsActivity : AppCompatActivity() {

    private lateinit var exp: ExpandableListView
    private lateinit var progress: ProgressBar

    private val groups = mutableListOf<String>()                           // exam UI names
    private val children = mutableMapOf<String, List<SubjectRow>>()        // per exam -> subjects rows

    private val adapter by lazy { ResultsExpandableAdapter(this, groups, children) }
    private val firestore by lazy { FirebaseFirestore.getInstance() }
    private val auth by lazy { FirebaseAuth.getInstance() }

    data class SubjectRow(val name: String, val displayMarks: String) // "78" or "N/A"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_results)

        exp = findViewById(R.id.expResults)
        progress = findViewById(R.id.progressBar)

        exp.setAdapter(adapter)

        loadAllExams()
    }

    private fun loadAllExams() {
        progress.visibility = View.VISIBLE
        groups.clear()
        children.clear()

        val uid = auth.uid ?: return
        val resultsColl = firestore.collection("users").document(uid).collection("results")

        var pending = Constants.EXAMS.size
        Constants.EXAMS.forEach { examUi ->
            val examId = Constants.examId(examUi)
            resultsColl.document(examId).get()
                .addOnSuccessListener { snap ->
                    val rows = mutableListOf<SubjectRow>()

                    // Map of subjectName -> marks (if exists)
                    val existing = mutableMapOf<String, Int>()
                    val arr = snap.get("subjects") as? List<Map<String, Any>>
                    arr?.forEach { m ->
                        val s = m["subjectName"] as? String ?: return@forEach
                        val mk = (m["marks"] as? Number)?.toInt()
                        if (mk != null) existing[s] = mk
                    }

                    // Build full subjects list with N/A fallback
                    Constants.SUBJECTS.forEach { subj ->
                        val mark = existing[subj]
                        rows.add(
                            SubjectRow(
                                name = subj,
                                displayMarks = mark?.toString() ?: "N/A"
                            )
                        )
                    }

                    groups.add(examUi)
                    children[examUi] = rows
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to load $examUi: ${it.message}", Toast.LENGTH_SHORT).show()
                    groups.add(examUi)
                    children[examUi] = Constants.SUBJECTS.map { s -> SubjectRow(s, "N/A") }
                }
                .addOnCompleteListener {
                    pending--
                    if (pending == 0) {
                        // Preserve configured order
                        groups.sortBy { Constants.EXAMS.indexOf(it) }
                        adapter.notifyDataSetChanged()
                        progress.visibility = View.GONE
                        // Expand first group for convenience
                        if (groups.isNotEmpty()) exp.expandGroup(0)
                    }
                }
        }
    }
}
