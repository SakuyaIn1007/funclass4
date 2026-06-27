package com.example.bookresources.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.bookresources.BookResourcesActivity
import com.example.bookresources.PDFShowActivity
import com.example.bookresources.R
import com.example.bookresources.databinding.ItemBookBinding
import com.example.bookresources.pojo.BookInfo

class BookResourcesAdapter(
    private var list:MutableList<BookInfo>
):RecyclerView.Adapter<BookResourcesAdapter.ViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBookBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        if(list==null){
            return 0
        }
        return list.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bookInfo = list.get(position)
        holder.bind(bookInfo)
    }

    inner class ViewHolder(
        private var binding: ItemBookBinding
    ):RecyclerView.ViewHolder(binding.root){
        private var isCollect = false
        fun bind(bookInfo: BookInfo) {
            binding.bookImg.setImageResource(bookInfo.bookImg)
            binding.bookName.text=bookInfo.bookName

            binding.collect.setOnClickListener{
                if(isCollect){
                    binding.collect.setImageResource(R.drawable.uncollect)
                    isCollect = false
                }else{
                    binding.collect.setImageResource(R.drawable.collect)
                    isCollect = true
                }
            }
            binding.bookImg.setOnClickListener {
                val intent = Intent(binding.root.context, PDFShowActivity::class.java)
                binding.root.context.startActivity(intent)
            }
        }
    }

}