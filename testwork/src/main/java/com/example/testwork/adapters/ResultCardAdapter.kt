package com.example.testwork.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.testwork.databinding.ItemAnswerCardBinding
import com.example.testwork.databinding.ItemResultStuBinding
import com.example.testwork.pojo.ResultQuestionInfo
import kotlin.reflect.typeOf

class ResultCardAdapter(
    private var list: MutableList<ResultQuestionInfo>?
) : RecyclerView.Adapter<ResultCardAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        var binding =
            ItemResultStuBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        if (list == null) {
            return 0
        }
        return list!!.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val resultQuestionInfo = list!!.get(position)
        holder.bind(resultQuestionInfo, position)
    }

    inner class ViewHolder(
        private var binding: ItemResultStuBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(resultQuestionInfo: ResultQuestionInfo, position: Int) {
            binding.textViewQuestion.text = resultQuestionInfo.question
            if (resultQuestionInfo.questionImg != null) {
                binding.questionImg.setImageResource(resultQuestionInfo.questionImg!!)
            }
            if (resultQuestionInfo.type == 1) {
                binding.choosesView.visibility = View.VISIBLE
                binding.shortAnswerView.visibility = View.GONE

                val choose = resultQuestionInfo.chooses
                binding.cvOption1.setText("A "+choose?.get(0)!!)
                binding.cvOption2.setText("B "+choose?.get(1)!!)
                binding.cvOption3.setText("C "+choose?.get(2)!!)
                binding.cvOption4.setText("D "+choose?.get(3)!!)
            } else {
                binding.choosesView.visibility = View.GONE
                binding.shortAnswerView.visibility = View.VISIBLE

                if (resultQuestionInfo.answerImg != null) {
                    binding.answerImg.setImageResource(resultQuestionInfo.answerImg!!)
                }
                binding.answerText.setText(resultQuestionInfo.answerText)
            }
            binding.questionAnswer.text = "正确答案："+resultQuestionInfo.questionAnswer
        }
    }
}