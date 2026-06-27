package com.example.teachergradenew

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.teachergradenew.databinding.ItemAnalyseBinding

class AnalyseAdapter(
    private val list:ArrayList<AnalyseData>
) : RecyclerView.Adapter<AnalyseAdapter.ViewHolder>(){

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding=ItemAnalyseBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        if(list==null){
            return 0
        }
        return list.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val analyseData = list.get(position)
        holder.bind(analyseData)
    }



    inner class ViewHolder(private val binding: ItemAnalyseBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(analyseData: AnalyseData){
            binding.title.text=analyseData.title
            val makeUp=analyseData.correctNum*100/analyseData.totalNum

            if (makeUp in 0..60) {
                binding.progressBar.progress = makeUp

                val colorStateList = ColorStateList.valueOf(ContextCompat.getColor(itemView.context, R.color.mainred))
                binding.progressBar.progressTintList = colorStateList

                binding.accuracy.setTextColor(ContextCompat.getColor(itemView.context, R.color.mainred)) // 红色
                binding.makeUp.setTextColor(ContextCompat.getColor(itemView.context, R.color.mainred)) // 红色

            } else if (makeUp in 61..85) {
                binding.progressBar.progress = makeUp


                val colorStateList = ColorStateList.valueOf(ContextCompat.getColor(itemView.context, R.color.mianyellow))
                binding.progressBar.progressTintList = colorStateList

                binding.accuracy.setTextColor(ContextCompat.getColor(itemView.context, R.color.mianyellow)) // 黄色
                binding.makeUp.setTextColor(ContextCompat.getColor(itemView.context, R.color.mianyellow)) // 黄色

            } else if (makeUp in 86..100) {
                binding.progressBar.progress = makeUp

                val colorStateList = ColorStateList.valueOf(ContextCompat.getColor(itemView.context, R.color.maingreen))
                binding.progressBar.progressTintList = colorStateList

                binding.accuracy.setTextColor(ContextCompat.getColor(itemView.context, R.color.maingreen)) // 绿色
                binding.makeUp.setTextColor(ContextCompat.getColor(itemView.context, R.color.maingreen)) // 绿色
            }


            binding.accuracy.text=makeUp.toString()+"%"
            binding.makeUp.text=analyseData.correctNum.toString()+"/"+analyseData.totalNum.toString()
        }
    }
}