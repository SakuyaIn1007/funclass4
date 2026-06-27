package com.example.funclass2.RecycleViewAdapter

import android.annotation.SuppressLint
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import com.example.funclass2.databinding.ItemAiRightAiBinding
import com.example.funclass2.databinding.ItemAiRightUserBinding
import com.example.funclass2.pojo.AiChat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter


class AIRightAdapter(private var aiChatList: ArrayList<AiChat>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    @SuppressLint("NewApi")
    private val formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss")

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            0 -> {
                var binding =
                    ItemAiRightAiBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                AiViewHolder(binding)
            }

            else -> {
                var binding = ItemAiRightUserBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                UserViewHolder(binding)
            }
        }
    }

    override fun getItemCount(): Int {
        if(aiChatList==null){
            return 0;
        }
        return aiChatList.size
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val currentDateTime = LocalDateTime.now()
        val time = currentDateTime.format(formatter)
        val aiChat = aiChatList.get(position)
        when (holder.itemViewType) {
            0 -> {
                val aiViewHolder = holder as AiViewHolder
                aiViewHolder.bind(aiChat.text, time)
            }

            else -> {
                val userViewHolder = holder as UserViewHolder
                userViewHolder.bind(aiChat.text, time)
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        val aiChat = aiChatList.get(position)
        return aiChat.roleId
    }

    inner class UserViewHolder(private var binding: ItemAiRightUserBinding) :
        RecyclerView.ViewHolder(binding.root) {
        @SuppressLint("NewApi")
        fun bind(text: String, time: String) {
            binding.time.setText(time)
            binding.text.setText(text)
        }
    }

    inner class AiViewHolder(private var binding: ItemAiRightAiBinding) :
        RecyclerView.ViewHolder(binding.root) {
        @SuppressLint("NewApi")
        fun bind(text: String, time: String) {
            binding.time.setText(time)
            binding.text.setText(text)
        }
    }

    fun changeList(aiChatList: ArrayList<AiChat>) {
        this.aiChatList = aiChatList
        notifyDataSetChanged()
    }

    fun getList(): ArrayList<AiChat> {
        return aiChatList
    }
}