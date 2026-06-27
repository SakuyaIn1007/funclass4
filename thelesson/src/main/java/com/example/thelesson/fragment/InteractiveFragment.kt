package com.example.thelesson.fragment

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import com.example.thelesson.LoadPreviewActivity
import com.example.thelesson.R
import com.example.thelesson.databinding.FragmentInteractiveBinding

class InteractiveFragment:Fragment() {
    private var selectedCard: CardView?=null
    private lateinit var binding:FragmentInteractiveBinding
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentInteractiveBinding.inflate(inflater,container,false)
        // 默认加载第一个Fragment
        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.fragment, Fragment())  // 添加新的Fragment
            .commitAllowingStateLoss()
        setSelectedCard(binding.teachCard)
        removeAndSwitchFragment(MainTeachFragment())
        // 为每个CardView设置点击事件，用于切换Fragment
        binding.teachCard.setOnClickListener {
            setSelectedCard(binding.teachCard)
            removeAndSwitchFragment(MainTeachFragment())
        }
        binding.talkCard.setOnClickListener {
            setSelectedCard(binding.talkCard)
            removeAndSwitchFragment(TalkFragment())
        }
        binding.backCard.setOnClickListener {

            showExitDialog()
        }
        return binding.root
    }
    private fun setSelectedCard(cardView: CardView) {
        // 重置之前选中的CardView背景颜色
        selectedCard?.setCardBackgroundColor(Color.WHITE)
        // 设置当前选中的CardView背景颜色
        cardView.setCardBackgroundColor(Color.parseColor("#FFD700"))
        // 更新当前选中的CardView
        selectedCard = cardView
    }
    private fun removeAndSwitchFragment(newFragment: Fragment) {
        val currentFragment = requireActivity().supportFragmentManager.findFragmentById(R.id.fragment)

        currentFragment?.let {
            requireActivity().supportFragmentManager.beginTransaction()
                .remove(it)  // 移除当前的Fragment
                .commitAllowingStateLoss()
        }
        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.fragment, newFragment)  // 添加新的Fragment
            .commitAllowingStateLoss()
    }
    private fun showExitDialog() {
        AlertDialog.Builder(requireContext())
            .setMessage("是否要发布下一次的课堂学习任务？")
            .setPositiveButton("确定") { _, _ ->
                // 跳转到另一个Activity
                val intent = Intent(requireActivity(), LoadPreviewActivity::class.java)
                startActivity(intent)
                requireActivity().finish()  // 结束当前Activity
            }
            .setNegativeButton("取消") { _, _ ->
                requireActivity().finish()  // 直接结束当前Activity
            }
            .create()
            .show()
    }

}