package com.example.testwork.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.testwork.R
import com.example.testwork.pojo.QuestionFormatted

class AnswerCardAdapter(
    private val questions: List<QuestionFormatted>,
    private val answeredQuestions: Set<Int>, // 已回答的题目ID
    private val onItemClicked: (Int) -> Unit // 点击答题卡项的回调
) : RecyclerView.Adapter<AnswerCardAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textViewQuestionNumber: TextView = view.findViewById(R.id.textViewQuestionNumber)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_answer_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val question = questions[position]
        holder.textViewQuestionNumber.text = (position + 1).toString()

        // 设置背景颜色，已回答的为蓝色，未回答的为默认颜色
        if (question.questionId in answeredQuestions) {
            holder.textViewQuestionNumber.setBackgroundResource(R.drawable.round_border_green)
        } else {
            holder.textViewQuestionNumber.setBackgroundResource(R.drawable.rounded_border)
        }

        holder.itemView.setOnClickListener {
            onItemClicked(position)
        }
    }

    override fun getItemCount(): Int {
        if (questions == null) {
            return 0
        }
        return questions.size
    }
}