package com.example.game.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.game.databinding.ItemChenyuBinding

class ChenYuBtnAdapter(private val idiomList: MutableList<Char>): RecyclerView.Adapter<ChenYuBtnAdapter.ChenYuBtnHolder>() {
    private lateinit var binding: ItemChenyuBinding
    private var itemWidth: Int = 0
    fun setItemWidth(width: Int) {
        itemWidth = width
    }
    inner class ChenYuBtnHolder(binding: ItemChenyuBinding):RecyclerView.ViewHolder(binding.root){
        val idiomTextView=binding.idiomSelect
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChenYuBtnHolder {
        binding= ItemChenyuBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ChenYuBtnHolder(binding)
    }

    override fun getItemCount(): Int {
        if(idiomList==null){
            return 0
        }
        return idiomList.size
    }
    // 点击事件监听器
    private var onCharClickListener: ((Char) -> Unit)? = null

    // 设置点击事件监听器
    fun setOnCharClickListener(listener: (Char) -> Unit) {
        onCharClickListener = listener
    }
    override fun onBindViewHolder(holder: ChenYuBtnHolder, position: Int) {
        val char=idiomList[position]
        holder.idiomTextView.text = char.toString()
        val params = holder.itemView.layoutParams
        params.width = itemWidth
        params.height = itemWidth // Set height equal to width
        holder.itemView.layoutParams = params
        holder.idiomTextView.setOnClickListener {
            onCharClickListener?.invoke(char)
        }
    }
    // 更新数据并通知适配器
    fun updateData(newCharList: List<Char>) {
        idiomList.clear()
        idiomList.addAll(newCharList)
        notifyDataSetChanged()
    }
}