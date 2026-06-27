package com.example.classroom.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.example.classroom.databinding.ItemYuxiBinding

class YuxiAdapter(var list: MutableList<com.example.classroom.Info.YuxiInfo>): RecyclerView.Adapter<YuxiAdapter.YuxiViewHolder>() {
    private lateinit var binding: ItemYuxiBinding



    inner class YuxiViewHolder(val binding:ItemYuxiBinding):RecyclerView.ViewHolder(binding.root){
        val img=binding.image
        val content=binding.content
        val title=binding.title
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): YuxiViewHolder {
        binding= ItemYuxiBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return YuxiViewHolder(binding)
    }

    override fun getItemCount(): Int =list.size

    override fun onBindViewHolder(holder: YuxiViewHolder, position: Int) {
        val info=list[position]
        Glide.with(holder.itemView.context)
            .load(info.drawable)
            .apply(RequestOptions().transform(RoundedCorners(8)))
            .into(holder.img)
        holder.title.text=info.title
        holder.content.text=info.message
        holder.itemView.alpha=0f

    }
    fun removeItem(position: Int) {
        list.removeAt(position)
        notifyItemRemoved(position)
        notifyDataSetChanged()
    }
}