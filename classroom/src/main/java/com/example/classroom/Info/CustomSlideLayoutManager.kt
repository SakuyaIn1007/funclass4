package com.example.classroom.Info

import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.dingmouren.layoutmanagergroup.slide.SlideLayoutManager
import com.example.classroom.activity.YuxiCardActivity

class CustomSlideLayoutManager(val recyclerView: RecyclerView,itemTouchHelper: ItemTouchHelper) : SlideLayoutManager(recyclerView,itemTouchHelper) {

        override fun onLayoutChildren(recycler: RecyclerView.Recycler?, state: RecyclerView.State?) {
            super.onLayoutChildren(recycler, state)

            for (i in 0 until childCount) {
                val view = getChildAt(i)
                view?.apply {
                    // 所有卡片大小相同，且叠加在一起
                    scaleX = 1f
                    scaleY = 1f
                    translationX = 0f
                    translationY = 0f
                    alpha = 1f - 0.1f * i
                }
            }

        }

        override fun onItemsRemoved(recyclerView: RecyclerView, positionStart: Int, itemCount: Int) {
            super.onItemsRemoved(recyclerView, positionStart, itemCount)
            // 确保在移除 item 后，立即刷新布局
            recyclerView.post {
                requestLayout()
            }
        }
    }
