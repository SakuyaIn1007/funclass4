package org.jxxy.debug.Adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import org.jxxy.debug.Entity.Homework
import org.jxxy.debug.R

class HomeworkAdapter(private var homeworks: List<Homework>) :
    RecyclerView.Adapter<HomeworkAdapter.HomeworkViewHolder>() {

    inner class HomeworkViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val idTextView: TextView = itemView.findViewById(R.id.selection_type)
        val titleTextView: TextView = itemView.findViewById(R.id.titleTextView)
        val descriptionTextView: TextView = itemView.findViewById(R.id.descriptionTextView)
        val dueDateTextView: TextView = itemView.findViewById(R.id.dueDateTextView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeworkViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_homework, parent, false)
        return HomeworkViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: HomeworkViewHolder, position: Int) {
        val currentHomework = homeworks[position]
        holder.idTextView.id = currentHomework.id
        holder.titleTextView.text = currentHomework.homeworkType
        holder.descriptionTextView.text = currentHomework.homeworkContent
        holder.dueDateTextView.text = currentHomework.end_time
    }

    override fun getItemCount(): Int {
        if(homeworks==null){
            return 0
        }
        return homeworks.size
    }
}