package com.example.communicatespace.defItems

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

class CustomDividerItemDecoration(private val dividerHeight: Int, private val dividerWidth: Int) : RecyclerView.ItemDecoration() {

    private val paint: Paint = Paint().apply {
        color = 0xFFCCCCCC.toInt() // 你可以设置你需要的颜色
        style = Paint.Style.FILL
    }

    override fun onDraw(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
        val childCount = parent.childCount
        for (i in 0 until childCount) {
            val child = parent.getChildAt(i)
            val params = child.layoutParams as RecyclerView.LayoutParams
            val left = child.left
            val right = child.right
            val top = child.bottom + params.bottomMargin
            val bottom = top + dividerHeight

            // 绘制分隔线
            c.drawRect(
                left + (right - left - dividerWidth) / 2f, // 中心对齐
                top.toFloat(),
                left + (right - left + dividerWidth) / 2f, // 中心对齐
                bottom.toFloat(),
                paint
            )
        }
    }

    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        outRect.bottom = dividerHeight
    }
}
