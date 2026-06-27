package com.example.funclass2.RecycleViewAdapter

import com.example.funclass2.pojo.AppIcon
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.funclass2.databinding.ItemAppsBinding

// RecyclerView 适配器类
class AppIconsAdapter(
    private val context: Context,
    private val appIcons: List<AppIcon>,
    private val listener: OnItemClickListener
) : RecyclerView.Adapter<AppIconsAdapter.ViewHolder>() {

    // 创建 ViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAppsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    // 绑定数据到 ViewHolder
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val appIcon = appIcons[position]
        holder.bind(appIcon,position)
    }

    override fun getItemCount(): Int {
        if(appIcons==null){
            return 0
        }
        return appIcons.size
    }

    // ViewHolder 类
    inner class ViewHolder(private val binding: ItemAppsBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(appIcon: AppIcon,position: Int) {
            binding.img.setImageResource(appIcon.iconResId)
            binding.name.text = appIcon.appNane
            binding.root.setOnClickListener {
                listener.onItemClick(appIcon)
            }
        }
    }

    // 定义 OnItemClickListener 接口
    interface OnItemClickListener {
        fun onItemClick(appIcon: AppIcon)
    }
}

