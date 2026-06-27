package com.example.testwork.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.testwork.R
import com.example.testwork.pojo.Exam

class ExamAdapter(private var items: List<Exam>, private val itemClickListener: OnItemClickListener) :
    RecyclerView.Adapter<ExamAdapter.ExamViewHolder>() {

    interface OnItemClickListener {
        fun onItemClick(exam: Exam)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExamViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_exam, parent, false)
        return ExamViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExamViewHolder, position: Int) {
        if (position >= 0 && position < items.size) {
            val item = items[position]
            holder.bind(item, itemClickListener)
        }
    }

    override fun getItemCount(): Int {
        if(items==null){
            return 0
        }
        return items.size
    }

    class ExamViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleTextView: TextView = itemView.findViewById(R.id.examTitle)
        private val startTime: TextView = itemView.findViewById(R.id.startTime)
        private val endTime: TextView = itemView.findViewById(R.id.endTime)

        fun bind(item: Exam, clickListener: OnItemClickListener) {
            titleTextView.text = item.examTitle
            startTime.text = "开始时间:" + item.startTime
            endTime.text = "截止时间:" + item.endTime
            itemView.setOnClickListener {
                clickListener.onItemClick(item)
            }
        }
    }
}
