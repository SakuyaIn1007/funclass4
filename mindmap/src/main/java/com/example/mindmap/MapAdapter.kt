package com.example.mindmap

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.swdtt.KnowledgeItem


class MapAdapter(private val items: List<KnowledgeItem>, private val itemClickListener: OnItemClickListener) :
    RecyclerView.Adapter<MapAdapter.HomeworkViewHolder>() {

    interface OnItemClickListener {   //点击事件的接口
        fun onItemClick(item: KnowledgeItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeworkViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.maplist_row, parent, false)
        return HomeworkViewHolder(view)
    }

    override fun onBindViewHolder(holder: HomeworkViewHolder, position: Int) {
        val item = items[position]
        holder.bind(item, itemClickListener)
    }

    override fun getItemCount(): Int {
        if(items==null){
            return 0
        }
        return items.size
    }

    class HomeworkViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textView: TextView = itemView.findViewById(R.id.nameTextView)

        fun bind(item: KnowledgeItem, clickListener: OnItemClickListener) {
            textView.text = item.name
            itemView.setOnClickListener {
                clickListener.onItemClick(item)
            }
        }
    }
}