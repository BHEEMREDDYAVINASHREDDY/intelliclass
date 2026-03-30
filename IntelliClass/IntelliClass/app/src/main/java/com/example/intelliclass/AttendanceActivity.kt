package com.example.intelliclass

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.zxing.integration.android.IntentIntegrator
import java.text.SimpleDateFormat
import java.util.*

class AttendanceActivity : AppCompatActivity() {

    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var tvSubject: TextView
    private lateinit var tvAttendancePercentage: TextView
    private lateinit var tvOverviewTitle: TextView
    private lateinit var rvSubjectsOverview: RecyclerView
    private lateinit var btnScanQR: Button
    private lateinit var adapter: StudentSubjectAdapter
    private val subjectList = mutableListOf<SubjectAttendanceModel>()
    private var currentSubject: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_attendance)

        firestore = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        tvSubject = findViewById(R.id.tvSubject)
        btnScanQR = findViewById(R.id.btnScanQR)
        tvAttendancePercentage = findViewById(R.id.tvAttendancePercentage)
        tvOverviewTitle = findViewById(R.id.tvOverviewTitle)
        rvSubjectsOverview = findViewById(R.id.rvSubjectsOverview)

        rvSubjectsOverview.layoutManager = GridLayoutManager(this, 2)
        adapter = StudentSubjectAdapter(subjectList) { subject ->
            Toast.makeText(this, "Selected: ${subject.subjectName}", Toast.LENGTH_SHORT).show()
        }
        rvSubjectsOverview.adapter = adapter

        btnScanQR.setOnClickListener { startQRScanner() }

        // Load overview when screen opens
        loadSubjectOverview()
    }

    // 🔹 Launch QR Scanner
    private fun startQRScanner() {
        tvSubject.text = "" // clear previous subject display
        tvSubject.visibility = android.view.View.GONE

        val integrator = IntentIntegrator(this)
        integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE)
        integrator.setPrompt("Align QR inside the box to mark attendance")
        integrator.setBeepEnabled(true)
        integrator.setOrientationLocked(true)
        integrator.captureActivity = PortraitCaptureActivity::class.java
        integrator.initiateScan()
    }

    // 🔹 Handle QR Scan Result
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        val result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data)
        if (result != null && result.contents != null) {
            val parts = result.contents.split("|")
            if (parts.size != 4) {
                Toast.makeText(this, "Invalid QR Code!", Toast.LENGTH_SHORT).show()
                return
            }

            val date = parts[0]
            val teacherStandard = parts[1]
            val subject = parts[2]
            val teacherId = parts[3]

            firestore.collection("users").document(auth.currentUser!!.uid)
                .get()
                .addOnSuccessListener { doc ->
                    val studentStandard = doc.getString("standard") ?: ""
                    if (studentStandard != teacherStandard) {
                        Toast.makeText(
                            this,
                            "⚠️ This QR is not for your class!",
                            Toast.LENGTH_LONG
                        ).show()
                        return@addOnSuccessListener
                    }

                    // ✅ Standards match
                    currentSubject = subject
                    markAttendance(date, teacherStandard, subject, teacherId)
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to fetch class info.", Toast.LENGTH_SHORT).show()
                }

        } else {
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

    // 🔹 Mark Attendance
    private fun markAttendance(date: String, standard: String, subject: String, teacherId: String) {
        val uid = auth.currentUser?.uid ?: return
        val attendanceId = "${date}_${standard}_${subject}_${teacherId}"

        firestore.collection("users").document(uid).get().addOnSuccessListener { doc ->
            val name = doc.getString("name") ?: "Student"
            val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())

            val dataMap = hashMapOf(
                "name" to name,
                "time" to time,
                "class" to standard,
                "subject" to subject,
                "teacherId" to teacherId
            )

            firestore.collection("Attendance").document(attendanceId)
                .collection("Students").document(uid)
                .set(dataMap)
                .addOnSuccessListener {
                    // ✅ Update UI with correct subject + timestamp
                    tvSubject.text = "✅ Attendance marked for $subject ($standard)\nTime: $time"
                    tvSubject.setTextColor(getColor(android.R.color.holo_green_dark))
                    tvSubject.visibility = android.view.View.VISIBLE

                    Toast.makeText(
                        this,
                        "✅ Attendance marked for $subject!",
                        Toast.LENGTH_SHORT
                    ).show()

                    loadSubjectOverview()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "❌ Failed to mark attendance!", Toast.LENGTH_SHORT).show()
                }
        }
    }

    // 🔹 Load Summary of All Subjects
    private fun loadSubjectOverview() {
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("Attendance").get().addOnSuccessListener { snapshot ->
            val summary = mutableMapOf<String, Pair<Int, Int>>() // subject -> (present, total)

            for (doc in snapshot.documents) {
                val id = doc.id
                if (id.contains("_")) {
                    val parts = id.split("_")
                    if (parts.size >= 3) {
                        val subject = parts[2]
                        val total = (summary[subject]?.second ?: 0) + 1
                        val studentDoc = doc.reference.collection("Students").document(uid)

                        studentDoc.get().addOnSuccessListener { record ->
                            val present =
                                (summary[subject]?.first ?: 0) + if (record.exists()) 1 else 0
                            summary[subject] = present to total
                            updateGrid(summary)
                        }
                    }
                }
            }
        }
    }

    // 🔹 Update Recycler Grid
    private fun updateGrid(summary: Map<String, Pair<Int, Int>>) {
        subjectList.clear()
        for ((subject, pair) in summary) {
            val (present, total) = pair
            val percentage = if (total > 0) (present * 100 / total) else 0
            subjectList.add(SubjectAttendanceModel(subject, percentage, present, total))
        }
        subjectList.sortByDescending { it.percentage }

        if (subjectList.isNotEmpty()) {
            tvOverviewTitle.visibility = android.view.View.VISIBLE
            rvSubjectsOverview.visibility = android.view.View.VISIBLE
        }
        adapter.notifyDataSetChanged()
    }
}
