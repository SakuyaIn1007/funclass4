package com.example.mygrade

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class RankingBoardAdapter(
    private val context: Context,
    private val rankingList: List<RankingInfo>
) : RecyclerView.Adapter<RankingBoardAdapter.RankingBoardViewHolder>() {

    inner class RankingBoardViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val number:TextView=view.findViewById(R.id.tv_RankingNumber)
        val photo: ImageView = view.findViewById(R.id.iv_RankingBoardPhoto)
        val name: TextView = view.findViewById(R.id.tv_RankingBoardName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RankingBoardViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.rankingboard_item, parent, false)
        return RankingBoardViewHolder(view)
    }

    override fun onBindViewHolder(holder: RankingBoardViewHolder, position: Int) {
        val rankingInfo = rankingList[position]
        holder.number.text=rankingInfo.number
        holder.photo.setImageResource(rankingInfo.photoResId)
        holder.name.text = rankingInfo.name
    }

    override fun getItemCount(): Int {
        if(rankingList==null){
            return 0
        }
        return rankingList.size
    }
}