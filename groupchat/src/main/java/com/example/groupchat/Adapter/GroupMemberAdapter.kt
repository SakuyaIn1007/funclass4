package com.example.groupchat.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.example.groupchat.Member
import com.example.groupchat.databinding.ItemGroupchatMemberBinding

class GroupMemberAdapter(var list:List<Member>): RecyclerView.Adapter<GroupMemberAdapter.GroupMemberViewHolder>() {
    private lateinit var binding: ItemGroupchatMemberBinding
    inner class GroupMemberViewHolder(binding:ItemGroupchatMemberBinding):RecyclerView.ViewHolder(binding.root){
        fun bind(member: Member){
            binding.textViewName.text=member.name
            Glide.with(itemView.context)
                .load(member.avatar)
                .apply(RequestOptions().transform(CircleCrop()))
                .into(binding.imageViewAvatar)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroupMemberViewHolder {
        binding= ItemGroupchatMemberBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return GroupMemberViewHolder(binding)
    }

    override fun getItemCount(): Int {
        if(list==null){
            return 0
        }
        return list.size
    }

    override fun onBindViewHolder(holder: GroupMemberViewHolder, position: Int) {
        val member=list.get(position)
        holder.bind(member)
    }
}