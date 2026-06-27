package com.example.teachertestwork.adapters


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.teachertestwork.R
import com.example.teachertestwork.databinding.ItemTestBinding

import com.example.teachertestwork.pojo.Test

class TestAdapter(private val tests: List<Test>) : RecyclerView.Adapter<TestAdapter.TestViewHolder>() {

    inner class TestViewHolder(val binding: ItemTestBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TestViewHolder {
        val binding = ItemTestBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TestViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TestViewHolder, position: Int) {
        val test = tests[position]
        if (test.testType==1){
            holder.binding.img.setImageResource(R.drawable.homework)
            holder.binding.examTitle.text = test.testTitle
            holder.binding.startTime.text = test.startTime
            holder.binding.endTime.text = test.endTime
        }else if (test.testType==2){
            holder.binding.img.setImageResource(R.drawable.app_iocn_test)
            holder.binding.examTitle.text = test.testTitle
            holder.binding.startTime.text = test.startTime
            holder.binding.endTime.text = test.endTime
        }

    }

    override fun getItemCount(): Int {
        if(tests==null){
            return 0
        }
        return tests.size
    }
}
