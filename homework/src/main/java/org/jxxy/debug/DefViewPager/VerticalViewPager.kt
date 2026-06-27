package org.jxxy.debug.DefViewPager

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.viewpager.widget.ViewPager

//.垂直滚动ViewPager：ViewPager一般都是横向滑动，自定义一个VerticalViewPager来交换其X轴和Y轴的运动事件，来做垂直滚动的ViewPager

class VerticalViewPager @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ViewPager(context ,attrs ){
    init {
//        设置viewpage 的切换动画 , 这里设置才能针指实现垂直滑动的viewpager
        setPageTransformer(true ,   DefaultTransformer())

    }
//    拦截touch 事件
    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        val intercept = super.onInterceptTouchEvent(swapEvent(ev))
        swapEvent(ev)
        return intercept
}

    override fun onTouchEvent(ev: MotionEvent): Boolean {
        return super.onTouchEvent(swapEvent(ev))
    }


    private fun swapEvent(event: MotionEvent): MotionEvent {
        // 获取宽高
        val width = width.toFloat()
        val height = height.toFloat()
        // 将Y轴的移动距离转变成X轴的移动距离
        val swappedX = (event.y / height) * width
        // 将X轴的移动距离转变成Y轴的移动距离
        val swappedY = (event.x / width) * height
        // 重设event的位置
        event.setLocation(swappedX, swappedY)
        return event
    }

    private inner class DefaultTransformer : ViewPager.PageTransformer {
        override fun transformPage(page: View, position: Float) {
            // 默认的页面变换逻辑，可以根据需要自定义
        }
    }
}