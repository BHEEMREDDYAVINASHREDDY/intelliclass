package com.example.intelliclass

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.intelliclass.databinding.ItemExpandableLessonBinding

class ExpandableLessonsAdapter(private var data: List<ClassLessonModel>) :
    RecyclerView.Adapter<ExpandableLessonsAdapter.ViewHolder>() {

    private var expandedState = BooleanArray(data.size) { false }

    inner class ViewHolder(val binding: ItemExpandableLessonBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemExpandableLessonBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount() = data.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val classData = data[position]

        // Prevent invalid index access
        if (position >= expandedState.size) return

        holder.binding.tvStandard.text = classData.standard
        holder.binding.expandIcon.setImageResource(
            if (expandedState[position]) R.drawable.ic_arrow_up else R.drawable.ic_arrow_drop_down
        )

        holder.binding.subjectContainer.visibility =
            if (expandedState[position]) View.VISIBLE else View.GONE

        holder.binding.subjectContainer.removeAllViews()
        for (lesson in classData.subjects) {
            val view = LayoutInflater.from(holder.itemView.context)
                .inflate(R.layout.item_subject_lesson, holder.binding.subjectContainer, false)

            view.findViewById<TextView>(R.id.tvSubjectName).text = "📘 ${lesson.subjectName}"
            view.findViewById<TextView>(R.id.tvChapters).text =
                "Chapters: ${lesson.chapters.joinToString(", ")}"

            holder.binding.subjectContainer.addView(view)
        }

        holder.binding.headerLayout.setOnClickListener {
            expandedState[position] = !expandedState[position]
            notifyItemChanged(position)
        }
    }

    // 🔹 Update adapter safely when new data arrives
    fun updateData(newData: List<ClassLessonModel>) {
        data = newData
        expandedState = BooleanArray(newData.size) { false }
        notifyDataSetChanged()
    }
}
