package com.example.testwork

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class DrawingView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private val paths = mutableListOf<Pair<Path, Paint>>() // 保存所有路径和画笔
    private var currentPath = Path() // 当前路径
    private val drawPaint = Paint().apply {
        color = Color.BLACK
        isAntiAlias = true
        strokeWidth = 5f
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val canvasPaint = Paint(Paint.DITHER_FLAG)

    // 是否处于橡皮擦模式
    private var isEraserMode = false

    override fun onDraw(canvas: Canvas) {
        // 绘制所有路径
        for (pathPair in paths) {
            canvas.drawPath(pathPair.first, pathPair.second)
        }
        // 绘制当前路径
        canvas.drawPath(currentPath, drawPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val touchX = event.x
        val touchY = event.y

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                if (isEraserMode) {
                    // 橡皮擦模式：擦除路径
                    erasePath(touchX, touchY)
                } else {
                    // 画笔模式：开始新的路径
                    currentPath = Path()
                    currentPath.moveTo(touchX, touchY)
                }
            }
            MotionEvent.ACTION_MOVE -> {
                if (isEraserMode) {
                    // 橡皮擦模式：擦除路径
                    erasePath(touchX, touchY)
                } else {
                    // 画笔模式：绘制路径
                    currentPath.lineTo(touchX, touchY)
                }
            }
            MotionEvent.ACTION_UP -> {
                if (!isEraserMode) {
                    currentPath.lineTo(touchX, touchY)
                    paths.add(Pair(currentPath, Paint(drawPaint)))
                    currentPath = Path() // 重置当前路径
                }
            }
            else -> return false
        }
        invalidate()
        return true
    }

    private fun erasePath(touchX: Float, touchY: Float) {
        val iterator = paths.iterator()
        while (iterator.hasNext()) {
            val (path, _) = iterator.next()
            val bounds = RectF()
            path.computeBounds(bounds, true)
            if (bounds.intersects(touchX, touchY, touchX, touchY)) {
                // 使用一个较大的矩形区域检查路径是否与触摸点交集
                val touchRect = RectF(touchX, touchY, touchX, touchY)
                val pathBounds = RectF()
                path.computeBounds(pathBounds, true)
                if (RectF.intersects(touchRect, pathBounds)) {
                    iterator.remove() // 移除整条路径
                }
            }
        }
    }

    // 设置画笔颜色
    fun setBrushColor(color: Int) {
        drawPaint.color = color
        isEraserMode = false
        drawPaint.xfermode = null
    }

    // 启用或禁用橡皮擦模式
    fun setEraserMode(isEraser: Boolean) {
        isEraserMode = isEraser
        if (isEraser) {
            drawPaint.xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
            drawPaint.strokeWidth = 50f // 橡皮擦的宽度
        } else {
            drawPaint.xfermode = null
            drawPaint.strokeWidth = 10f // 画笔宽度
        }
    }

    fun clearCanvas() {
        paths.clear() // 清空所有路径
        currentPath.reset() // 重置当前路径
        invalidate() // 重新绘制
    }

}