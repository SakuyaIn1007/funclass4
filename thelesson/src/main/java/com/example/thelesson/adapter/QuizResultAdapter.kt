package com.example.thelesson.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.thelesson.R
import com.example.thelesson.defItems.QuizResult

class QuizResultAdapter(private val quizResults: List<QuizResult>) : RecyclerView.Adapter<QuizResultAdapter.QuizResultViewHolder>() {

    class QuizResultViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameTextView: TextView = view.findViewById(R.id.tv_QuizResultName)
        val resultTextView: TextView = view.findViewById(R.id.tv_StudentQuizResult)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuizResultViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.quizreeult_item, parent, false)
        return QuizResultViewHolder(view)
    }

    override fun onBindViewHolder(holder: QuizResultViewHolder, position: Int) {
        val quizResult = quizResults[position]
        holder.nameTextView.text = quizResult.name
        holder.resultTextView.text = quizResult.result
    }

    override fun getItemCount():Int{
        if(quizResults==null){
            return 0
        }
        return quizResults.size
    }

    fun addQuizResult(result: QuizResult) {
        (quizResults as MutableList).add(result)
        notifyItemInserted(quizResults.size - 1)
    }
}
