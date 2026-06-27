package com.example.thelesson.adapter

import ClassInfo
import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.thelesson.R
import com.example.thelesson.databinding.ItemTeacherclassBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TeacherClassAdapter(private val context: Context, private val messages: List<ClassInfo>, private val itemClickListener: OnItemClickListener) :
    RecyclerView.Adapter<TeacherClassAdapter.MessageViewHolder>() {


    interface OnItemClickListener {
        fun onItemClick(classInfo: ClassInfo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val binding = ItemTeacherclassBinding.inflate(LayoutInflater.from(parent.context), parent, false)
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

    inner class MessageViewHolder(private val binding: ItemTeacherclassBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(classInfo: ClassInfo) {

            binding.textClassName.text=classInfo.className


            binding.startClass.setOnClickListener {
                println("1")
                itemClickListener.onItemClick(classInfo)
            }

        }
    }
}
