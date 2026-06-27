package com.example.interactivevideo.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.request.RequestOptions
import com.example.interactivevideo.ChenRanActivity
import com.example.interactivevideo.VideoShowActivity
import com.example.interactivevideo.databinding.ItemVideoBinding
import com.example.interactivevideo.pojo.VideoInfo

class InteractiveVideoAdapter(
    private var list:MutableList<VideoInfo>
):RecyclerView.Adapter<InteractiveVideoAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemVideoBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        if(list==null){
            return 0
        }
        return list.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val viewInfo = list.get(position)
        holder.bind(viewInfo)
    }

    inner class ViewHolder(private var binding:ItemVideoBinding):
        RecyclerView.ViewHolder(binding.root){
        fun bind(viewInfo: VideoInfo){
//            Glide.with(binding.root)
//                .load(viewInfo.imgCover)
//                .apply(RequestOptions.bitmapTransform(CircleCrop()))
//                .diskCacheStrategy(DiskCacheStrategy.ALL)
//                .into(binding.imgCover)
            binding.imgCover.setImageResource(viewInfo.imgCover)
            binding.videoTime.text = viewInfo.videoTime
            binding.intro.text = viewInfo.intro
            binding.info.text = viewInfo.info

            binding.cardCover.setOnClickListener{
                val intent = Intent(binding.root.context,ChenRanActivity::class.java)
                binding.root.context.startActivity(intent)
            }
        }
    }
    interface ClickInterface {
        fun ClickMethod() {
        }
    }
}