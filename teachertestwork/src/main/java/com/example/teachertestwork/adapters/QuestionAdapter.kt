package com.example.teachertestwork.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.teachertestwork.databinding.ItemQuestionBinding
import com.example.teachertestwork.pojo.Question

class QuestionAdapter(private val questions: List<Question>) :
    RecyclerView.Adapter<QuestionAdapter.QuestionViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuestionViewHolder {
        val binding = ItemQuestionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return QuestionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QuestionViewHolder, position: Int) {
        holder.bind(questions[position])
    }

    override fun getItemCount(): Int = questions.size

    inner class QuestionViewHolder(private val binding: ItemQuestionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(question: Question) {
            binding.tvQuestionContent.text = question.questionContent

            if (question.questionImageRes != null) {
                binding.ivQuestionImage.visibility = View.VISIBLE
                binding.ivQuestionImage.setImageResource(question.questionImageRes)
            } else {
                binding.ivQuestionImage.visibility = View.GONE
            }


            if (question.options[0]==""){
                binding.tvOption1.visibility=View.GONE
            }else{
                binding.tvOption1.text = question.options[0]
            }

            if (question.options[1]==""){
                binding.tvOption2.visibility=View.GONE
            }else{
                binding.tvOption2.text = question.options[1]
            }

            if (question.options[2]==""){
                binding.tvOption3.visibility=View.GONE
            }else{
                binding.tvOption3.text = question.options[2]
            }

            if (question.options[3]==""){
                binding.tvOption4.visibility=View.GONE
            }else{
                binding.tvOption4.text = question.options[3]
            }

            binding.tvStudentAnswer.text = "学生答案: ${question.studentAnswer}"
        }
    }
}
