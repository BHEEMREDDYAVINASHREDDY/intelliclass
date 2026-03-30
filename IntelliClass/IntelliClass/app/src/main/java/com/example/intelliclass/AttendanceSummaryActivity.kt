package com.example.intelliclass

import android.Manifest
import android.app.DatePickerDialog
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class AttendanceSummaryActivity : AppCompatActivity() {

    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var spinnerStandard: Spinner
    private lateinit var spinnerSubject: Spinner
    private lateinit var btnChooseDate: Button
    private lateinit var tvSelectedDate: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnExport: Button
    private lateinit var adapter: AttendanceSummaryAdapter

    private val studentList = mutableListOf<StudentModel>()
    private var selectedStandard: String? = null
    private var selectedSubject: String? = null
    private var selectedDate: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_attendance_summary)

        firestore = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        spinnerStandard = findViewById(R.id.spinnerStandard)
        spinnerSubject = findViewById(R.id.spinnerSubject)
        btnChooseDate = findViewById(R.id.btnChooseDate)
        tvSelectedDate = findViewById(R.id.tvSelectedDate)
        recyclerView = findViewById(R.id.recyclerView)
        progressBar = ProgressBar(this)
        btnExport = findViewById(R.id.btnExport)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = AttendanceSummaryAdapter(studentList)
        recyclerView.adapter = adapter

        checkStoragePermission()
        loadTeacherData()

        spinnerStandard.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedStandard = parent?.getItemAtPosition(position).toString()
                loadSubjects()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spinnerSubject.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedSubject = parent?.getItemAtPosition(position).toString()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        btnChooseDate.setOnClickListener {
            showDatePickerDialog()
        }

        btnExport.setOnClickListener {
            exportAttendanceToExcel()
        }
    }

    private fun loadTeacherData() {
        val user = auth.currentUser ?: return
        firestore.collection("users").document(user.uid)
            .get()
            .addOnSuccessListener { doc ->
                val standards = doc.get("standards") as? List<*> ?: emptyList<Any>()
                if (standards.isNotEmpty()) {
                    val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, standards.map { it.toString() })
                    spinnerStandard.adapter = adapter
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load teacher data", Toast.LENGTH_SHORT).show()
            }
    }

    private fun loadSubjects() {
        val user = auth.currentUser ?: return
        firestore.collection("users").document(user.uid)
            .get()
            .addOnSuccessListener { doc ->
                val subjects = doc.get("subjects") as? List<*> ?: emptyList<Any>()
                if (subjects.isNotEmpty()) {
                    val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, subjects.map { it.toString() })
                    spinnerSubject.adapter = adapter
                }
            }
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val datePicker = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val selected = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
                selectedDate = selected
                tvSelectedDate.text = "Selected: $selected"
                loadAttendanceRecords()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePicker.show()
    }

    private fun loadAttendanceRecords() {
        val teacherId = auth.currentUser?.uid ?: return
        val date = selectedDate ?: return
        val standard = selectedStandard ?: return
        val subject = selectedSubject ?: return

        val attendanceId = "${date}_${standard}_${subject}_$teacherId"
        studentList.clear()
        progressBar.visibility = View.VISIBLE

        firestore.collection("Attendance").document(attendanceId)
            .collection("Students")
            .get()
            .addOnSuccessListener { snapshot ->
                for (studentDoc in snapshot.documents) {
                    val name = studentDoc.getString("name") ?: "Unknown"
                    val time = studentDoc.getString("time") ?: "-"
                    studentList.add(StudentModel(name, time))
                }

                progressBar.visibility = View.GONE
                adapter.notifyDataSetChanged()

                if (studentList.isEmpty()) {
                    Toast.makeText(this, "No students found for selected date", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                progressBar.visibility = View.GONE
                Toast.makeText(this, "Failed to load attendance records", Toast.LENGTH_SHORT).show()
            }
    }

    // ✅ Export Function
    private fun exportAttendanceToExcel() {
        if (studentList.isEmpty()) {
            Toast.makeText(this, "No data to export", Toast.LENGTH_SHORT).show()
            return
        }

        val standard = selectedStandard ?: "Unknown Class"
        val subject = selectedSubject ?: "Unknown Subject"
        val date = selectedDate ?: SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        try {
            val folder = File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "AttendanceReports")
            if (!folder.exists()) folder.mkdirs()

            val fileName = "${standard}_${subject}_$date.csv"
            val file = File(folder, fileName)

            val fos = FileOutputStream(file)
            fos.write("Student Name,Time Marked\n".toByteArray())

            for (student in studentList) {
                val line = "${student.name},${student.time}\n"
                fos.write(line.toByteArray())
            }

            fos.close()

            Toast.makeText(this, "✅ CSV exported: ${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "❌ Failed to export: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }


    private fun checkStoragePermission() {
        val permission = Manifest.permission.WRITE_EXTERNAL_STORAGE
        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(permission), 100)
        }
    }
}
