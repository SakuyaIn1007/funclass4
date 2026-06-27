package com.example.teachertestwork.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.teachertestwork.R
import com.example.teachertestwork.databinding.ItemQuestionCardBinding

class QuestionCardAdapter(
    private var numCount: Int,
    private val clickInterface: ClickInterface
): RecyclerView.Adapter<QuestionCardAdapter.ViewHolder>() {
    private var selectedId = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        var binding = ItemQuestionCardBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return numCount
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(position+1)
    }

    inner class ViewHolder(
        private var binding: ItemQuestionCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(theCount:Int) {
            if ((theCount-1)==selectedId){
                binding.textViewQuestionNumber.setBackgroundResource(R.drawable.round_border_green)
            }
            binding.textViewQuestionNumber.text = theCount.toString()
            binding.textViewQuestionNumber.setOnClickListener {
                clickInterface.clickMethod(theCount-1)
            }
        }
    }

    fun updateSelectedId(id:Int){
        selectedId = id
        notifyDataSetChanged()
    }

    interface ClickInterface {
        fun clickMethod(position:Int) {
        }
    }
}