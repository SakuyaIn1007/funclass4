package com.example.funclass2.FragmentAdapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import com.example.funclass2.Fragment.LoginActivityFragments.LoginFragment
import com.example.funclass2.Fragment.LoginActivityFragments.RegFragment


class LoginFragmentPagerAdapter(fm: FragmentManager) : FragmentPagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {

    override fun getItem(position: Int): Fragment {
        return when (position) {
            0 -> LoginFragment()
            1 -> RegFragment()
            else -> Fragment()
        }
    }

    override fun getCount(): Int {
        return 2 // 返回 Tab 数量
    }

}