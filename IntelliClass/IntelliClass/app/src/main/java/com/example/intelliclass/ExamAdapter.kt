package com.example.intelliclass

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.intelliclass.databinding.ItemExamBinding
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class ExamAdapter(private val exams: List<ExamModel>) :
    RecyclerView.Adapter<ExamAdapter.ExamViewHolder>() {

    inner class ExamViewHolder(val binding: ItemExamBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExamViewHolder {
        val binding = ItemExamBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ExamViewHolder(binding)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ExamViewHolder, position: Int) {
        val exam = exams[position]
        val sdf = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault())

        holder.binding.apply {
            tvSubject.text = exam.subject
            tvType.text = exam.type
            tvSyllabus.text = "Syllabus: ${exam.syllabus}"
            tvDateTime.text = "${exam.examDate} | ${exam.startTime} - ${exam.endTime}"

            try {
                val examTime = sdf.parse("${exam.examDate} ${exam.startTime}")
                examTime?.let {
                    val diffMillis = examTime.time - System.currentTimeMillis()
                    val days = TimeUnit.MILLISECONDS.toDays(diffMillis)
                    val hours = TimeUnit.MILLISECONDS.toHours(diffMillis) % 24
                    tvCountdown.text = when {
                        diffMillis <= 0 -> "Exam Started!"
                        days > 0 -> "$days days left"
                        hours > 0 -> "$hours hours left"
                        else -> "Few minutes left"
                    }
                }
            } catch (e: Exception) {
                tvCountdown.text = ""
            }
        }
    }

    override fun getItemCount() = exams.size
}
