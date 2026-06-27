package com.example.thelesson.fragment

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.thelesson.R
import com.example.thelesson.databinding.FragmentTalkBinding

class TalkFragment: Fragment() {
    private lateinit var binding:FragmentTalkBinding
    private var selectedCard: CardView?=null
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentTalkBinding.inflate(inflater,container,false)
        binding.free.setOnClickListener {
            setSelectedCard(binding.free)
        }
        binding.group1.setOnClickListener {
            setSelectedCard(binding.group1)
        }
        binding.group2.setOnClickListener {
            setSelectedCard(binding.group2)
        }
        binding.group3.setOnClickListener {
            setSelectedCard(binding.group3)
        }
        binding.group4.setOnClickListener {
            setSelectedCard(binding.group4)
        }
        binding.group5.setOnClickListener {
            setSelectedCard(binding.group5)
        }
        binding.group6.setOnClickListener {
            setSelectedCard(binding.group6)
        }
        return binding.root
    }
    private fun setSelectedCard(cardView: CardView) {
        // 重置之前选中的CardView背景颜色
        selectedCard?.setCardBackgroundColor(Color.WHITE)
        // 设置当前选中的CardView背景颜色
        cardView.setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.yellow))
        // 更新当前选中的CardView
        selectedCard = cardView
    }
}