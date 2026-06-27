package com.example.funclass2.RecycleViewAdapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.funclass2.databinding.ItemMessageBinding
import com.example.funclass2.pojo.Message
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.random.Random

class MessageAdapter(private val context: Context, private val messages: List<Message>) :
    RecyclerView.Adapter<MessageAdapter.MessageViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val binding = ItemMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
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

    inner class MessageViewHolder(private val binding: ItemMessageBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(message: Message) {
            binding.textIcon.text = message.subject.first().toString()
            binding.textIcon.background.setTint(getRandomColor())
            binding.textMessage.text = message.content
            binding.publisher.text = message.publisher

            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            // 创建 SimpleDateFormat 对象用于格式化日期
            val outputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

            // 解析日期字符串
            val date = inputFormat.parse(message.publishTime)
                // 格式化日期
            binding.publishTime.text = outputFormat.format(date)

        }
    }

    private fun getRandomColor(): Int {
        // 定义颜色列表
        val colors = listOf(
            Color.parseColor("#15bc84"), // 绿
            Color.parseColor("#007aff"), // 蓝
            Color.parseColor("#ff9501")  // 黄
        )
        // 从颜色列表中随机选择一种颜色
        return colors.random()
    }
}