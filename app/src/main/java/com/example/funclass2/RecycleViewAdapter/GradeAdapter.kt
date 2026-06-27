package com.example.funclass2.RecycleViewAdapter

import com.example.funclass2.pojo.GradeInfo
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.funclass2.R
import com.example.funclass2.databinding.ItemGradeBinding

class GradeAdapter(private val context: Context, private val messages: List<GradeInfo>) :
    RecyclerView.Adapter<GradeAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemGradeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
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

    inner class ViewHolder(private val binding: ItemGradeBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(gradeInfo: GradeInfo) {
            binding.tvHomeworkTitle.text=gradeInfo.testName

            val resId = if(gradeInfo.grade in 0..69){
                R.drawable.c1
            } else if (gradeInfo.grade in 70..84) {
                R.drawable.b1
            } else if (gradeInfo.grade in 85..100){
                R.drawable.a1
            } else {
                R.drawable.not_judge
            }

            binding.gradeImg.setImageResource(resId)
        }
    }

}