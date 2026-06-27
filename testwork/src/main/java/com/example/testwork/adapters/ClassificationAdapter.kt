package com.example.testwork.adapters

import android.graphics.Color
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.testwork.pojo.HomeworkItem
import com.example.testwork.R

class ClassificationAdapter(
    private val items: List<HomeworkItem>,
    private val itemClickListener: OnItemClickListener
) : RecyclerView.Adapter<ClassificationAdapter.HomeworkViewHolder>() {
    private var selectedPosition: Int = -1

    interface OnItemClickListener {   //点击事件的接口
        fun onItemClick(item: HomeworkItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeworkViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.item_title_stu, parent, false)
        return HomeworkViewHolder(view)
    }

    override fun onBindViewHolder(holder: HomeworkViewHolder, position: Int) {
        val item = items[position]
        if (position == selectedPosition) {
            holder.itemView.setBackgroundColor(Color.parseColor("#ededed"))
            // 设置选中背景颜色
        } else {
            holder.itemView.setBackgroundColor(Color.WHITE) // 设置默认背景颜色
        }
        holder.itemView.setOnClickListener {
            Log.e("???", "onBindViewHolder: ")
            // 先记录当前位置
            val previousPosition = selectedPosition
            selectedPosition = holder.adapterPosition // 更新选中位置
            // 如果之前选中的项不等于当前项
            if (previousPosition != RecyclerView.NO_POSITION && previousPosition != selectedPosition) {
                notifyItemChanged(previousPosition) // 更新之前选中的项
            }
            notifyItemChanged(selectedPosition) // 更新当前选中的项
            //点击事件
            itemClickListener.onItemClick(item)
        }
        holder.bind(item,itemClickListener)
    }

    override fun getItemCount(): Int {
        if (items == null) {
            return 0
        }
        return items.size
    }

    inner class HomeworkViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val iconView: ImageView = itemView.findViewById(R.id.icon1)
        private val textView: TextView = itemView.findViewById(R.id.text1)
        fun bind(item: HomeworkItem, clickListener: OnItemClickListener) {
            iconView.setImageResource(item.iconResId)
            textView.text = item.name

        }
    }
    fun setPosition(position: Int){
        val lastPosition = selectedPosition
        selectedPosition = position
        notifyItemChanged(lastPosition)
        notifyItemChanged(selectedPosition)
    }
}