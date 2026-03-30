package com.example.intelliclass

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.intelliclass.databinding.ItemClassLessonsBinding

class AllLessonsAdapter(private val data: List<ClassLessonModel>) :
    RecyclerView.Adapter<AllLessonsAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemClassLessonsBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemClassLessonsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount() = data.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val classData = data[position]
        holder.binding.tvStandard.text = classData.standard

        // Inflate subjects dynamically
        holder.binding.subjectContainer.removeAllViews()
        for (lesson in classData.subjects) {
            val subjectView = LayoutInflater.from(holder.itemView.context)
                .inflate(R.layout.item_subject_lesson, holder.binding.subjectContainer, false)

            val tvSubject = subjectView.findViewById<TextView>(R.id.tvSubjectName)
            val tvChapters = subjectView.findViewById<TextView>(R.id.tvChapters)

            tvSubject.text = "📘 ${lesson.subjectName}"
            tvChapters.text = "Chapters: ${lesson.chapters.joinToString(", ")}"

            holder.binding.subjectContainer.addView(subjectView)
        }
    }
}
