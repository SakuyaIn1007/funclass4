package com.example.mygrade


import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

import com.example.mygrade.databinding.HomeworkscoreItemBinding

class GradeAdapter(private val context: Context, private val messages: List<GradeInfo>) :
    RecyclerView.Adapter<GradeAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = HomeworkscoreItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val message = messages[position]
        holder.bind(message)
    }

    override fun getItemCount(): Int {
        if(messages==null){
            return 0
        }
        return messages.size
    }

    inner class ViewHolder(private val binding: HomeworkscoreItemBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(gradeInfo: GradeInfo) {
            binding.tvHomeworkTitle.text=gradeInfo.testName

            val resId = if(gradeInfo.grade in 0..69){
                R.drawable.grade_c
            } else if (gradeInfo.grade in 70..84) {
                R.drawable.grade_b
            } else{
                R.drawable.grade_a
            }
            binding.gradeImg.setImageResource(resId)
        }
    }
}

