package com.example.funclass2.RecycleViewAdapter

import com.example.funclass2.pojo.Homework
import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.funclass2.MainActivity
import com.example.funclass2.R
import com.example.funclass2.databinding.ItemHomeworkBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeworkAdapter(private val context: Context, private val messages: List<Homework>) :
    RecyclerView.Adapter<HomeworkAdapter.MessageViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val binding = ItemHomeworkBinding.inflate(LayoutInflater.from(parent.context), parent, false)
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

    inner class MessageViewHolder(private val binding: ItemHomeworkBinding) : RecyclerView.ViewHolder(binding.root) {
        @SuppressLint("SimpleDateFormat")
        fun bind(homework: Homework) {

            val startTime=homework.startTime
            val endTime=homework.endTime



            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val outputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

            val currentDate = Date()
            val startDate = inputFormat.parse(startTime)
            val endDate = inputFormat.parse(endTime)
            var title=homework.subject

            val totalTimeMillis = endDate.time - startDate.time
            // 计算剩余时间毫秒数
            val remainingTimeMillis = endDate.time - currentDate.time
            // 计算剩余天数、小时数、分钟数

            val progressPercentage: Double

            if (currentDate.time < startDate.time) {
                progressPercentage = 100.0
                title="${homework.subject}(作业未开始)"
            } else if (totalTimeMillis != 0L) {
                val remainingTimeMillis = endDate.time - currentDate.time
                if (remainingTimeMillis >= 0) {
                    progressPercentage = (remainingTimeMillis.toDouble() / totalTimeMillis.toDouble()) * 100
                } else {
                    progressPercentage = 0.0
                    title="${homework.subject}(作业已截止)"
                }
            } else {
                progressPercentage = 0.0
            }

            val days = remainingTimeMillis / (1000 * 60 * 60 * 24)
            val hours = (remainingTimeMillis % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60)
            val minutes = (remainingTimeMillis % (1000 * 60 * 60)) / (1000 * 60)

            // 格式化为 HH:mm 格式的时间字符串
            val formattedCurrentDate = outputFormat.format(currentDate)
            val formattedStartTime = outputFormat.format(startDate!!)
            val formattedEndTime = outputFormat.format(endDate!!)

            binding.progressBar.progress = progressPercentage.toInt()


            val startColor = ContextCompat.getColor(binding.root.context, R.color.green)
            val endColor = ContextCompat.getColor(binding.root.context, R.color.red)


            // 创建一个渐变色的ColorStateList对象
            val currentColors = intArrayOf(getColorForValue(1-progressPercentage.toFloat() / 100))

            val colorStateList = ColorStateList(arrayOf(intArrayOf()), currentColors)

            binding.progressBar.progressTintList = colorStateList
            binding.tvEndTime.text = "截止时间 $formattedEndTime"
            binding.tvHomeworkTitle.text = title

        }

        private fun getColorForValue(value: Float): Int {
            return when {
                1-value > 0.7 -> ContextCompat.getColor(context, R.color.maingreen) // 绿色
                1-value > 0.3 -> ContextCompat.getColor(context, R.color.mianyellow) // 黄色
                else -> ContextCompat.getColor(context, R.color.mainred)       // 橙红色
            }
        }

        // 插值计算颜色
//        private fun interpolateColor(startColor: Int, endColor: Int, position: Float): Int {
//            val startA = Color.alpha(startColor)
//            val startR = Color.red(startColor)
//            val startG = Color.green(startColor)
//            val startB = Color.blue(startColor)
//
//            val endA = Color.alpha(endColor)
//            val endR = Color.red(endColor)
//            val endG = Color.green(endColor)
//            val endB = Color.blue(endColor)
//
//            // 计算中间色的插值
//            val interpolatedA = (startA + (endA - startA) * position).toInt()
//            val interpolatedR = (startR + (endR - startR) * position).toInt()
//            val interpolatedG = (startG + (endG - startG) * position).toInt()
//            val interpolatedB = (startB + (endB - startB) * position).toInt()
//
//            // 增加中间色的亮度
//            val brightnessFactor = 1.2f // 调整亮度的因子
//            val interpolatedColor = Color.rgb(
//                (interpolatedR * brightnessFactor).toInt().coerceIn(0, 255),
//                (interpolatedG * brightnessFactor).toInt().coerceIn(0, 255),
//                (interpolatedB * brightnessFactor).toInt().coerceIn(0, 255)
//            )
//
//            return Color.argb(interpolatedA, Color.red(interpolatedColor), Color.green(interpolatedColor), Color.blue(interpolatedColor))
//        }

    }
}
