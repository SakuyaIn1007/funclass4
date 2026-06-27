package com.example.teachertestwork.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.teachertestwork.databinding.ItemFolderBinding
import com.example.teachertestwork.pojo.BankInfo

class ItemFolderAdapter(
    private var list: MutableList<BankInfo>,
    private val leftClickInterface: LeftClickInterface
) : RecyclerView.Adapter<ItemFolderAdapter.ViewHolder>() {
    private var delete_flag = false

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFolderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        if (list == null) {
            return 0
        }
        return list.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bankInfo = list.get(position)
        holder.bind(bankInfo)
    }

    inner class ViewHolder(
        private var binding: ItemFolderBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(bankInfo: BankInfo) {
            if (delete_flag) {
                binding.deleteFlag.visibility = View.VISIBLE
            } else {
                binding.deleteFlag.visibility = View.GONE
            }
            binding.name.text = bankInfo.name
            binding.folder.setImageResource(bankInfo.img)
            binding.folder.setOnClickListener {
                if (delete_flag) {
                    list.remove(bankInfo)
                    notifyDataSetChanged()
                } else {
                    leftClickInterface.leftClickMethod()
                }
            }
        }
    }

    fun updateList(list: MutableList<BankInfo>) {
        this.list = list
        notifyDataSetChanged()
    }

    fun updateDeleteFlag(boolean: Boolean) {
        delete_flag = boolean
        notifyDataSetChanged()
    }

    interface LeftClickInterface {
        fun leftClickMethod() {
        }
    }

}