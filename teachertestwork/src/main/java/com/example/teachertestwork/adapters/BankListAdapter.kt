package com.example.teachertestwork.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.teachertestwork.R
import com.example.teachertestwork.databinding.ItemBankDetailBinding
import com.example.teachertestwork.pojo.QuestionInfo
import com.example.teachertestwork.pojo.QuestionInfoo

class BankListAdapter(var list:MutableList<QuestionInfoo>): RecyclerView.Adapter<BankListAdapter.BankListViewHolder>() {
    private lateinit var binding: ItemBankDetailBinding



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BankListViewHolder{
        binding= ItemBankDetailBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return BankListViewHolder(binding)
    }

    override fun getItemCount(): Int =list.size
    override fun onBindViewHolder(holder: BankListViewHolder, position: Int) {
        val questionInfo = list[position]
        holder.bind(questionInfo,position)


    }
    // 设置所有项的选中状态
    fun updateList(questionList: MutableList<QuestionInfoo>){
        this.list=questionList
        notifyItemRangeChanged(0,list.size)
    }
    inner class BankListViewHolder(val binding:ItemBankDetailBinding): RecyclerView.ViewHolder(binding.root) {
        fun bind(questionInfo: QuestionInfoo,position: Int) {
            Log.e("love","$position")
            binding.tvNumber.text = "题目 ${position + 1}"
            binding.textViewQuestion.text = questionInfo.question_title
            // 根据数据模型中的状态设置按钮背景
            binding.selectItem.setBackgroundResource(
                if (questionInfo.isSelected) R.drawable.bank_selected else R.drawable.bank_select
            )

            // 处理点击事件
            binding.selectItem.setOnClickListener {
                // 切换选中状态
                questionInfo.isSelected = !questionInfo.isSelected
                notifyItemChanged(position)
            }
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