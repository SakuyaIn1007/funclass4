package com.example.funclass2.FragmentAdapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentStatePagerAdapter
import androidx.viewpager.widget.ViewPager
import com.example.funclass2.Fragment.FragmentTwo
import com.example.funclass2.Fragment.MainActivityFragments.FragmentFour
import com.example.funclass2.Fragment.MainActivityFragments.FragmentOne
import com.example.funclass2.Fragment.MainActivityFragments.FragmentTeacher
import com.example.funclass2.Fragment.MainActivityFragments.FragmentThree

class MyFragmentPagerAdapter(
    fm: FragmentManager,
) : FragmentStatePagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT){
    private var list: ArrayList<Fragment> = ArrayList()

    init {
        list.apply {
            add(FragmentOne())
            add(FragmentTwo())
            add(FragmentThree())
            add(FragmentFour())
        }
    }

    override fun getItem(position: Int): Fragment {
        return list[position]
    }

    override fun getCount(): Int {
        if(list==null){
            return 0;
        }
        return list.size // 返回 Tab 数量
    }

    fun updateFragment(viewPager:ViewPager) {
        list[0] = FragmentTeacher() // 更新第一个 Fragment
        notifyDataSetChanged()
        // 强制 ViewPager 重新创建 Fragment
        // 这里假设 ViewPager 的实例为 viewPager
        viewPager.setCurrentItem(list.size-1, false) // 切换到第二个 Fragment
        viewPager.post {
            viewPager.setCurrentItem(0, false) // 再切回第一个 Fragment
        }
    }
}



