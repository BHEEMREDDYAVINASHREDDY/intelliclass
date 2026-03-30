package com.example.intelliclass

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class StudentSubjectAdapter(
    private val subjects: List<SubjectAttendanceModel>,
    private val onClick: (SubjectAttendanceModel) -> Unit
) : RecyclerView.Adapter<StudentSubjectAdapter.SubjectViewHolder>() {

    inner class SubjectViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvSubjectName: TextView = view.findViewById(R.id.tvSubjectName)
        val tvStats: TextView = view.findViewById(R.id.tvStats)
        val progressBar: ProgressBar = view.findViewById(R.id.progressBar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SubjectViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_subject_card, parent, false)
        return SubjectViewHolder(view)
    }

    override fun onBindViewHolder(holder: SubjectViewHolder, position: Int) {
        val subject = subjects[position]
        holder.tvSubjectName.text = subject.subjectName
        holder.tvStats.text = "${subject.percentage}% (${subject.present}/${subject.total})"
        holder.progressBar.progress = subject.percentage

        // 🎨 Color logic
        when {
            subject.percentage >= 75 -> holder.progressBar.progressTintList =
                android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#4CAF50"))
            subject.percentage >= 50 -> holder.progressBar.progressTintList =
                android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FFC107"))
            else -> holder.progressBar.progressTintList =
                android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#F44336"))
        }

        holder.itemView.setOnClickListener { onClick(subject) }
    }

    override fun getItemCount(): Int = subjects.size
}
