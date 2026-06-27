// TestWorkAdapter.kt
package com.example.testwork.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.testwork.R
import com.example.testwork.pojo.TestWork

class HomeworkAdapter(private var items: List<TestWork>, private val itemClickListener: OnItemClickListener) :
    RecyclerView.Adapter<HomeworkAdapter.TestWorkViewHolder>() {

    interface OnItemClickListener {
        fun onItemClick(testWork: TestWork)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TestWorkViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_testwork, parent, false)
        return TestWorkViewHolder(view)
    }

    override fun onBindViewHolder(holder: TestWorkViewHolder, position: Int) {
        if (position >= 0 && position < items.size) {
            val item = items[position]
            holder.bind(item, itemClickListener)
        } else {
            // 处理超出范围的情况（可以选择忽略）
        }
    }

    override fun getItemCount(): Int {
        if(items==null){
            return 0
        }
        return items.size
    }

    class TestWorkViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleTextView: TextView = itemView.findViewById(R.id.testTitle)
        private val startTime: TextView = itemView.findViewById(R.id.startTime)
        private val endTime: TextView = itemView.findViewById(R.id.endTime)

        fun bind(item: TestWork, clickListener: OnItemClickListener) {
            titleTextView.text = item.testTitle
            startTime.text="开始时间:"+item.startTime
            endTime.text="截止时间:"+item.endTime
            itemView.setOnClickListener {
                clickListener.onItemClick(item)
                Log.e("err2323", "onItemClick: "+213123123 )
            }
        }
    }
}
