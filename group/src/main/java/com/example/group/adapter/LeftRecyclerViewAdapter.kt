package com.example.group.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.group.databinding.ItemLeftBinding
import com.example.group.response.ClassInfo

class LeftRecyclerViewAdapter(
    private var list: List<ClassInfo>,
    private val leftClickInterface: LeftClickInterface
) : RecyclerView.Adapter<LeftRecyclerViewAdapter.leftRecyclerViewHolder>() {
    private lateinit var binding: ItemLeftBinding
    private val TAG = "---"

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): leftRecyclerViewHolder {
        binding = ItemLeftBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return leftRecyclerViewHolder(binding)
    }

    override fun getItemCount(): Int {
        if(list==null){
            return 0
        }
        return list.size
    }

    override fun onBindViewHolder(holder: leftRecyclerViewHolder, position: Int) {
        val classInfo = list.get(position)
        holder.bind(classInfo)
    }

    fun setList(list: List<ClassInfo>) {
        this.list = list
    }

    inner class leftRecyclerViewHolder(private val binding: ItemLeftBinding) :
        RecyclerView.ViewHolder(binding.root){
        fun bind(classInfo: ClassInfo) {
            binding.text.text = classInfo.subject?.firstOrNull().toString()
            binding.teacher.text = classInfo.className
            binding.all.setOnClickListener{
                leftClickInterface.leftClickMethod(classInfo)
            }
        }
    }
    interface LeftClickInterface {
        fun leftClickMethod(classInfo: ClassInfo) {
        }
    }
}