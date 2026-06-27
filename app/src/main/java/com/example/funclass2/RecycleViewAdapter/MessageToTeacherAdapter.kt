package com.example.funclass2.RecycleViewAdapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.request.RequestOptions
import com.example.funclass2.databinding.ItemMessageToTeacherBinding
import com.example.funclass2.pojo.LeaveMessageData

class MessageToTeacherAdapter(private val list: ArrayList<LeaveMessageData>) :
    RecyclerView.Adapter<MessageToTeacherAdapter.ViewHolder>() {
    private lateinit var binding: ItemMessageToTeacherBinding

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        binding=ItemMessageToTeacherBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        if(list==null){
            return 0
        }
        return list.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val leaveMessageData = list.get(position)
        holder.bind(leaveMessageData)
    }


    inner class ViewHolder(private val binding: ItemMessageToTeacherBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(leaveMessageData:LeaveMessageData) {
            Glide.with(binding.root)
                .load(leaveMessageData.headImg)
                .apply(RequestOptions.bitmapTransform(CircleCrop()))
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(binding.headImg)
            binding.username.text=leaveMessageData.username
            binding.message.text=leaveMessageData.message
        }
    }
}