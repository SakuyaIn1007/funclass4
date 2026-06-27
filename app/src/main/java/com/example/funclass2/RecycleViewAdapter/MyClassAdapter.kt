package com.example.funclass2.RecycleViewAdapter

import com.example.funclass2.pojo.ClassInfo
import com.example.funclass2.pojo.Homework
import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.funclass2.R
import com.example.funclass2.databinding.ItemMyclassBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MyClassAdapter(private val context: Context, private val messages: List<ClassInfo> ,private val itemClickListener: OnItemClickListener) :
    RecyclerView.Adapter<MyClassAdapter.MessageViewHolder>() {


    interface OnItemClickListener {
        fun onItemClick(classInfo: ClassInfo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val binding = ItemMyclassBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MessageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        val message = messages[position]
        holder.bind(message)
    }

    override fun getItemCount(): Int {
        if(messages==null){
            return 0
        }
        return messages.size
    }

    inner class MessageViewHolder(private val binding: ItemMyclassBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(classInfo: ClassInfo) {

            binding.textClassName.text=classInfo.className

            if(position==0){
                binding.startClass.setImageResource(R.drawable.cb1)
            }

            binding.root.setOnClickListener {
                itemClickListener.onItemClick(classInfo)
            }

        }
    }
}
