package com.example.communicatespace.defItems

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import androidx.viewpager.widget.ViewPager
import cn.youngkaaa.yviewpager.YViewPager

class NoSwipeableViewPager : YViewPager {

    constructor(context: Context) : super(context)

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        // 禁止ViewPager滑动
        return false
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        // 禁止ViewPager滑动
        return false
    }
}