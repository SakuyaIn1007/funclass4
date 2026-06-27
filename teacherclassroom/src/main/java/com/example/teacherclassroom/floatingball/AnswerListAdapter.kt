package com.example.teacherclassroom.floatingball

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.teacherclassroom.R

class AnswerListAdapter(private val answerMessages: List<Pair<String, Boolean>>) :
    RecyclerView.Adapter<AnswerListAdapter.AnswerViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AnswerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.quizreeult_item, parent, false)
        return AnswerViewHolder(view)
    }

    override fun onBindViewHolder(holder: AnswerViewHolder, position: Int) {
        val (name, isCorrect) = answerMessages[position]
        holder.bind(name, isCorrect)
    }

    override fun getItemCount(): Int {
        if(answerMessages==null){
            return 0
        }
        return answerMessages.size
    }

    inner class AnswerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val quizResultNameTextView: TextView = itemView.findViewById(R.id.tv_QuizResultName)
        private val studentQuizResultTextView: TextView = itemView.findViewById(R.id.tv_StudentQuizResult)

        fun bind(name: String, isCorrect: Boolean) {
            quizResultNameTextView.text = name
            studentQuizResultTextView.text = if (isCorrect) "回答正确" else "回答错误"
            val color = if (isCorrect) {
                ContextCompat.getColor(itemView.context, R.color.correct_answer_color)
            } else {
                ContextCompat.getColor(itemView.context, R.color.incorrect_answer_color)
            }
            studentQuizResultTextView.setTextColor(color)
        }
    }
}
