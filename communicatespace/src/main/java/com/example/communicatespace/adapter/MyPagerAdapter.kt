package com.example.communicatespace.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import com.example.communicatespace.Fragment.ContactRight_Fragment

class MyPagerAdapter(fm:FragmentManager) :FragmentPagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT
)
{
    override fun getCount(): Int =4

    override fun getItem(position: Int): Fragment {
        return when(position){
            0-> ContactRight_Fragment.newInstance("1")
            1-> ContactRight_Fragment.newInstance("2")
            2-> ContactRight_Fragment.newInstance("3")
            3-> ContactRight_Fragment.newInstance("4")
            else->Fragment()
        }
    }
}