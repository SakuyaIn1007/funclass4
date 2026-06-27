package com.example.teachergradenew

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HomeworkGradeAdapter(private val homeworkGrades: List<HomeworkGrade>) :
    RecyclerView.Adapter<HomeworkGradeAdapter.HomeworkGradeViewHolder>() {

    class HomeworkGradeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titleTextView: TextView = view.findViewById(R.id.tvHomeworkTitle)
        val gradeImageView: ImageView = view.findViewById(R.id.gradeImg)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeworkGradeViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_homeworkgrade, parent, false)
        return HomeworkGradeViewHolder(view)
    }

    override fun onBindViewHolder(holder: HomeworkGradeViewHolder, position: Int) {
        val homeworkGrade = homeworkGrades[position]
        holder.titleTextView.text = homeworkGrade.title
        // 根据分数或其他条件设置图片
        holder.gradeImageView.setImageResource(homeworkGrade.gradeImageRes)
    }

    override fun getItemCount(): Int = homeworkGrades.size
}

data class HomeworkGrade(val title: String, val gradeImageRes: Int)
