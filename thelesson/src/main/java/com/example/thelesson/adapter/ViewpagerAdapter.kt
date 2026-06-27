package com.example.thelesson.adapter


import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.thelesson.fragment.CommunicateFragment
import com.example.thelesson.fragment.MembersFragment

class ViewPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> CommunicateFragment()  // 聊天Fragment
            1 -> MembersFragment()  // 成员Fragment
            else -> CommunicateFragment()
        }
    }
}