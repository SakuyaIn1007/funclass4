package com.example.funclass2.RecycleViewAdapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.funclass2.databinding.ItemTeacherRatingBinding
import com.example.funclass2.pojo.RankingInfo
import com.example.mygrade.R

class RatingAdapter(private val rankingList: MutableList<RankingInfo>) :
    RecyclerView.Adapter<RatingAdapter.RatingViewHolder>() {
        private lateinit var binding: ItemTeacherRatingBinding
    inner class RatingViewHolder(binding:ItemTeacherRatingBinding):RecyclerView.ViewHolder(binding.root){
        val number=binding.tvRankingNumber
        val photo=binding.ivRankingBoardPhoto
        val name=binding.tvRankingBoardName
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RatingViewHolder {
        binding= ItemTeacherRatingBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return RatingViewHolder(binding)
    }

    override fun getItemCount(): Int {
        if(rankingList==null){
            return 0
        }
        return rankingList.size
    }
    override fun onBindViewHolder(holder: RatingViewHolder, position: Int) {
        val rankingInfo = rankingList[position]
        holder.number.text=rankingInfo.number
        holder.photo.setImageResource(rankingInfo.photoResId)
        holder.name.text = rankingInfo.name
    }


}
