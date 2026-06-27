package com.example.teachertestwork.adapters

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.teachertestwork.R
import com.example.teachertestwork.databinding.ItemGradingBinding
import com.example.teachertestwork.fragments.Student
import com.example.teachertestwork.fragments.StudentDetailsFragment


class GradingAdapter(private val studentList: List<Student>) :
    RecyclerView.Adapter<GradingAdapter.GradingViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GradingViewHolder {
        val binding = ItemGradingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GradingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GradingViewHolder, position: Int) {
        val student = studentList[position]
        holder.bind(student)
    }

    override fun getItemCount(): Int {
        if(studentList==null){
            return 0
        }
        return studentList.size
    }

    inner class GradingViewHolder(private val binding: ItemGradingBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(student: Student) {
            binding.tvStudentId.text = "学生ID: ${student.studentId}"
            binding.tvUsername.text = "用户名: ${student.username}"
            binding.tvStudentAnswer.text = "学生答案: ${student.studentAnswer}"
            binding.tvGrade.text = "成绩:"
            if (student.accomplish==1){
                binding.tvAccomplishSituation.text = "已完成"
                binding.tvAccomplishSituation.setTextColor(
                    ContextCompat.getColor(binding.root.context, R.color.correct_answer_color)
                )
            }else{
                binding.tvAccomplishSituation.text = "未完成"
                binding.tvAccomplishSituation.setTextColor(
                    ContextCompat.getColor(binding.root.context, R.color.incorrect_answer_color)
                )
            }

            // 初始化时设置默认图片
            binding.ivGrade.setImageResource(R.drawable.not_judge)

            binding.root.setOnClickListener {
                val studentId = studentList[adapterPosition].studentId
                val studentName = studentList[adapterPosition].username
                val bundle = Bundle().apply {
                    putInt("studentId", studentId)
                    putString("studentName",studentName)
                }

                val fragment = StudentDetailsFragment().apply {
                    arguments = bundle
                }
                val fragmentManager = (binding.root.context as AppCompatActivity).supportFragmentManager
                fragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, fragment)
                    .addToBackStack(null)
                    .commit()
            }

            val gradeOptions = binding.root.context.resources.getStringArray(R.array.grade_options)
            val adapter = ArrayAdapter(binding.root.context, android.R.layout.simple_spinner_item, gradeOptions)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerGrade.adapter = adapter

            binding.spinnerGrade.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                    val selectedGrade = gradeOptions[position]
                    when (selectedGrade) {
                        "A" -> binding.ivGrade.setImageResource(R.drawable.grade_a)
                        "B" -> binding.ivGrade.setImageResource(R.drawable.grade_b)
                        "C" -> binding.ivGrade.setImageResource(R.drawable.grade_c)
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                    // 确保在没有选择时显示默认图片
                    Log.d("23e2", "onNothingSelected: ")
                    binding.ivGrade.setImageResource(R.drawable.not_judge)
                }
            }
        }
    }
}
