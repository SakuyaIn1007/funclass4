package com.example.game.defItems

import android.content.Context
import androidx.recyclerview.widget.GridLayoutManager

class NoScrollGridLayoutManager(context: Context, spanCount: Int) : GridLayoutManager(context, spanCount) {

    override fun canScrollVertically(): Boolean {
        return false // 禁止垂直滚动
    }

    override fun canScrollHorizontally(): Boolean {
        return false // 禁止水平滚动
    }
}