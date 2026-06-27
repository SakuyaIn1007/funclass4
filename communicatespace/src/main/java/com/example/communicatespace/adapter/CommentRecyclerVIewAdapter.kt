package com.example.communicatespace.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.communicatespace.ItemContact
import com.example.communicatespace.databinding.ItemCommunicateCommentBinding
import com.example.communicatespace.pojo.CommentData
import com.example.communicatespace.pojo.SendCommentInfo

class CommentRecyclerViewAdapter(var list:List<SendCommentInfo>):
    RecyclerView.Adapter<CommentRecyclerViewAdapter.CommentViewHolder>() {
    class CommentViewHolder(binding: ItemCommunicateCommentBinding):RecyclerView.ViewHolder(binding.root){
        val textView=binding.itemComment
        val name=binding.itemUser
    }

    private lateinit var binding: ItemCommunicateCommentBinding

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        binding= ItemCommunicateCommentBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return CommentViewHolder(binding)
    }

    override fun getItemCount(): Int {
        if(list==null){
            return 0
        }
        return list.size
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        holder.name.text="${list[position].userName}:"
        holder.textView.text="${list[position].message}"
    }


    fun setList(list: ArrayList<SendCommentInfo>){
        this.list=list
        notifyDataSetChanged()
    }
}