package org.jxxy.debug.Adapter

import org.jxxy.debug.Fragment.WrongQuestionsFragment
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import org.jxxy.debug.Fragment.ExamFragment
import org.jxxy.debug.Fragment.HomeWorkFragment


//用于在 ViewPager 中管理多个 Fragment  --构造函数 FragmentManager管理生命周期的
class MyFragmentPagerAdapter(fm: FragmentManager) : FragmentPagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {


    //根据传入的位置参数position 返回一个fragment == 根据位置动态的设置fragment实例
    override fun getItem(position: Int): Fragment {
        return when (position) {
            0 -> WrongQuestionsFragment()
            1 ->  ExamFragment()
            2 ->   HomeWorkFragment()
            else -> Fragment()
        }
    }

    //限制页数
    override fun getCount(): Int {
        return 4 // 返回 Tab 数量
    }

}