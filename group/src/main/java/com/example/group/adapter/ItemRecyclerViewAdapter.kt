package com.example.group.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.request.RequestOptions
import com.example.group.databinding.ItemRightItemBinding
import com.example.group.response.StudentGroupInfo

class ItemRecyclerViewAdapter(private var list: List<StudentGroupInfo>) :
    RecyclerView.Adapter<ItemRecyclerViewAdapter.ViewHolder>() {

    private lateinit var binding: ItemRightItemBinding

    class ViewHolder(private val binding: ItemRightItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(studentGroupInfo: StudentGroupInfo) {
            Glide.with(binding.root)
                .load(studentGroupInfo.studentImg)
                .apply(RequestOptions.bitmapTransform(CircleCrop()))
                .into(binding.headImg)
            binding.name.text = studentGroupInfo.studentName
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        binding = ItemRightItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        if(list==null){
            return 0
        }
        return list.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val studentGroupInfo = list.get(position)
        holder.bind(studentGroupInfo)
    }
}