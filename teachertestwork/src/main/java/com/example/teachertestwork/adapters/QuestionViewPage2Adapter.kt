package com.example.teachertestwork.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.teachertestwork.databinding.FragmentBankQuestionBinding
import com.example.teachertestwork.pojo.QuestionInfo

class QuestionViewPage2Adapter(
    private var questionInfoList: MutableList<QuestionInfo>
):RecyclerView.Adapter<QuestionViewPage2Adapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = FragmentBankQuestionBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        if(questionInfoList==null){
            return 0
        }
        return questionInfoList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val questionInfo = questionInfoList.get(position)
        holder.bind(questionInfo)
    }

    inner class ViewHolder(
        private val binding: FragmentBankQuestionBinding
    ):RecyclerView.ViewHolder(binding.root){
        fun bind(questionInfo: QuestionInfo) {
            binding.textViewQuestion.text = questionInfo.question_title
            if(questionInfo.question_img!=null){
                binding.questionImg.setImageResource(questionInfo.question_img!!)
            }
            if(questionInfo.question_type == 1){
                //单选
                binding.radioGroupOptions.visibility = View.VISIBLE
                val chooseList = questionInfo.question_chooses
                binding.rbQuizOption1.text = "A、${chooseList?.get(0)}"
                binding.rbQuizOption2.text = "B、${chooseList?.get(1)}"
                binding.rbQuizOption3.text = "C、${chooseList?.get(2)}"
                binding.rbQuizOption4.text = "D、${chooseList?.get(3)}"
            }else if(questionInfo.question_type == 2){
                //多选
                binding.constraintLayoutCheckBoxOptions.visibility = View.VISIBLE
                val chooseList = questionInfo.question_chooses
                binding.cbQuizOption1.text = "A、${chooseList?.get(0)}"
                binding.cbQuizOption2.text = "B、${chooseList?.get(0)}"
                binding.cbQuizOption3.text = "C、${chooseList?.get(0)}"
                binding.cbQuizOption4.text = "D、${chooseList?.get(0)}"
            }else if(questionInfo.question_type == 3){
                //判断
                binding.TFradioGroupOptions.visibility = View.VISIBLE
                binding.rbTFQuizOption1.text = "正确"
                binding.rbTFizOption2.text = "错误"
            }
            binding.questionAnswer.text = "正确答案："+questionInfo.question_answer
        }
    }
}