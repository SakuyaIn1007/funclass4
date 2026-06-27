package com.example.gamemodule.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.english.EnglishLinkActivity
import com.example.english.EnglishWordActivity
import com.example.game.ChenYuActivity
import com.example.game.MathActivity
import com.example.gamemodule.databinding.ItemGameBinding
import com.example.gamemodule.pojo.GameInfo

class ItemGameAdapter(
    private val gameInfoList: MutableList<GameInfo>
) : RecyclerView.Adapter<ItemGameAdapter.ViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemGameBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        if (gameInfoList == null) {
            return 0
        }
        return gameInfoList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val gameInfo = gameInfoList.get(position)
        holder.bind(gameInfo)
    }

    inner class ViewHolder(
        private val binding: ItemGameBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(gameInfo: GameInfo) {
            if (gameInfo.gameImg != null) {
                binding.gameImg.setImageResource(gameInfo.gameImg!!)
            }
            binding.gameName.text = gameInfo.gameName
            binding.gameCard.setOnClickListener {
                if(gameInfo.gameName.equals("成语填空")){
                    val intent = Intent(binding.root.context, ChenYuActivity::class.java)
                    binding.root.context.startActivity(intent)
                }
                if(gameInfo.gameName.equals("单词接龙")){
                    val intent = Intent(binding.root.context, EnglishWordActivity::class.java)
                    binding.root.context.startActivity(intent)
                }
                if(gameInfo.gameName.equals("数字故事")){
                    val intent = Intent(binding.root.context, MathActivity::class.java)
                    binding.root.context.startActivity(intent)
                }
                if(gameInfo.gameName.equals("单词连连看")){
                    val intent = Intent(binding.root.context, EnglishLinkActivity::class.java)
                    binding.root.context.startActivity(intent)
                }

            }
        }
    }
}