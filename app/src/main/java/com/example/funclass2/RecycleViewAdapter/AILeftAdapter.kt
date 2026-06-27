package com.example.funclass2.RecycleViewAdapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.funclass2.databinding.ItemAiLeftBinding
import com.example.funclass2.pojo.AiChat
import com.example.funclass2.pojo.AiChatData

class AILeftAdapter(
    private var list:ArrayList<AiChatData>,
    private val leftClickInterface: LeftClickInterface,
) :RecyclerView.Adapter<AILeftAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        var binding=ItemAiLeftBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        if(list==null){
            return 0;
        }
        return list.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        var aiChatData = list.get(position)
        holder.bind(aiChatData)
    }

    inner class ViewHolder(private var binding:ItemAiLeftBinding)
        :RecyclerView.ViewHolder(binding.root){
        fun bind(aiChatData: AiChatData){
            binding.text.setText(aiChatData.chatTitle)
            binding.itemCard.setOnClickListener{
                leftClickInterface.leftClickMethod(aiChatData.aiChatList)
            }
        }
    }

    //外置接口
    interface LeftClickInterface {
        fun leftClickMethod(aiChatList: ArrayList<AiChat>) {
        }
    }
    fun getList():ArrayList<AiChatData>{
        return list
    }
    fun changeList(list: ArrayList<AiChatData>){
        this.list=list
        notifyDataSetChanged()
    }
}