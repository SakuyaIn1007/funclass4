package com.example.communicatespace.adapter

import android.app.Dialog
import android.content.Context
import android.view.LayoutInflater
import android.view.RoundedCorner
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.example.communicatespace.R
import com.example.communicatespace.databinding.ItemForumPictureBinding
import com.github.chrisbanes.photoview.PhotoView

class ImagePictureAdapter(val list:List<String>): RecyclerView.Adapter<ImagePictureAdapter.PictureViewHolder>() {

    private lateinit var binding:ItemForumPictureBinding
    inner class PictureViewHolder(binding:ItemForumPictureBinding):RecyclerView.ViewHolder(binding.root){
        val img=binding.picture
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PictureViewHolder {
        binding= ItemForumPictureBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return PictureViewHolder(binding)
    }

    override fun getItemCount(): Int {
        if(list==null){
            return 0
        }
        return list.size
    }

    override fun onBindViewHolder(holder: PictureViewHolder, position: Int) {
        val img=list.get(position)


        holder.img.setOnClickListener {
            showImageDialog(holder.itemView.context, img)
        }


        Glide.with(holder.itemView.context)
            .load(img)
            .apply(RequestOptions().transform(RoundedCorners(4)))
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(holder.img)
    }

    private fun showImageDialog(context: Context, imageUrl: String) {
        val dialog = Dialog(context, android.R.style.Theme_Black_NoTitleBar_Fullscreen )

        dialog.setContentView(R.layout.dddialog_fullscreen_image)

        // 将 ImageView 替换为 PhotoView
        val photoView = dialog.findViewById<PhotoView>(R.id.fullscreen_image)

        Glide.with(context)
            .load(imageUrl)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(photoView)

        dialog.show()

        // 点击图片或 Dialog 时关闭
        photoView.setOnClickListener {
            dialog.dismiss()
        }
    }
}