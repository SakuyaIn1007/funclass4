package com.example.funclass2.canvas

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.util.AttributeSet
import android.util.Log
import android.util.TypedValue
import android.view.View
import androidx.core.content.ContextCompat

class WordGroupView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private val TAG = WordGroupView::class.java.simpleName

    // 文字绘制画笔
    private val mTextPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val mSublinePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val drawPointList = mutableListOf<DrawPoint>()
    private var keyWords = listOf<String>()

    private val colors = intArrayOf(
        Color.parseColor("#15bc84"),
        Color.parseColor("#007aff"),
        Color.parseColor("#f15640"),
        Color.parseColor("#ff9501"),
        Color.parseColor("#222831"),
        Color.parseColor("#b55400")
//        ContextCompat.getColor(context, R.color.a1),
//        ContextCompat.getColor(context, R.color.a2),
//        ContextCompat.getColor(context, R.color.a3),
//        ContextCompat.getColor(context, R.color.a4),
//        ContextCompat.getColor(context, R.color.a5),
//        ContextCompat.getColor(context, R.color.a6),
//        ContextCompat.getColor(context, R.color.a7),
//        ContextCompat.getColor(context, R.color.a8),
//        ContextCompat.getColor(context, R.color.a9),
//        ContextCompat.getColor(context, R.color.a10)
    )

    // 文字展示最小可用宽高
    private var mMinTextWidth = 0
    private var mMinTextHeight = 0

    // 最小可展示文字大小
    private val mMinFontSize: Int

    private var mPoints: Array<IntArray>? = null
    private var mMaxXPointCount = 0
    private var mMaxYPointCount = 0

    private var mMaxLength = 0
    private var mMinLength = 0

    init {
        mMinFontSize = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP, 10f,
            context.resources.displayMetrics
        ).toInt()

        mTextPaint.style = Paint.Style.FILL
        mTextPaint.textSize = mMinFontSize.toFloat()

        val textBound = Rect()
        mTextPaint.getTextBounds("正", 0, 1, textBound)

        mMinTextWidth = textBound.width()
        mMinTextHeight = textBound.height()

        Log.e(TAG, "$mMinTextWidth-$mMinTextHeight")
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        mMaxXPointCount = w / mMinTextWidth
        mMaxYPointCount = h / mMinTextHeight

        mPoints = Array(mMaxXPointCount) { IntArray(mMaxYPointCount) }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // 设置画板背景为透明
        canvas.drawColor(Color.TRANSPARENT)

        //widget=4表示单个文字占用空间为4x4,其他类似
        for (i in 4 downTo 2) {
            buildPoints(mPoints, getFullContent(i), i, 0)
        }

        for (point in drawPointList) {
            point.draw(canvas)
        }
    }

    private fun getFullContent(widget: Int): Array<String> {
        val maxCount = mMaxXPointCount * mMaxYPointCount * widget * widget
        val currMaxItemCount = (Math.random() * maxCount).toInt()
        var maxItems = Array(currMaxItemCount) { "" }
        for (i in maxItems.indices) {
            maxItems[i] = keyWords[(Math.random() * keyWords.size).toInt()]
        }
        if (maxItems.isEmpty()) {
            maxItems = arrayOf(keyWords[0])
        }
        return maxItems
    }

    private fun buildPoints(points: Array<IntArray>?, maxItems: Array<String>, widget: Int, index: Int) {
        if (index > maxItems.size - 1 || capacityOut(points, widget, maxItems[index])) return

        val randomPointX = (Math.random() * mMaxXPointCount).toInt()
        val randomPointY = (Math.random() * mMaxYPointCount).toInt()

        var isBuildSuc = false
        if (isCanFull(points, randomPointX, randomPointY) && isCanDraw(points, randomPointX, randomPointY, maxItems[index], widget)) {
            for (i in randomPointX until randomPointX + maxItems[index].length * widget) {
                for (j in randomPointY until randomPointY + widget) {
                    points!![i][j] = 1
                }
            }
            drawPointList.add(DrawPoint(randomPointX, randomPointY, maxItems[index], widget))
            isBuildSuc = true
        } else {
            buildPoints(points, maxItems, widget, index)
        }

        if (isBuildSuc) {
            buildPoints(points, maxItems, widget, index + 1)
        }
    }

    private fun capacityOut(points: Array<IntArray>?, widget: Int, maxItem: String): Boolean {
        var isCapacityOut = true
        for (i in points!!.indices) {
            for (j in points[i].indices) {
                if (isCanDraw(points, i, j, maxItem, widget)) {
                    isCapacityOut = false
                    break
                }
            }
        }
        return isCapacityOut
    }

    private fun isCanDraw(points: Array<IntArray>?, randomPointX: Int, randomPointY: Int, maxItem: String, widget: Int): Boolean {
        var isCanFull = false
        if (isOutHorizontal(randomPointX + maxItem.length * widget) && isOutVertical(randomPointY + widget)) {
            isCanFull = true
            for (i in randomPointX until randomPointX + maxItem.length * widget) {
                for (j in randomPointY until randomPointY + widget) {
                    if (!isCanFull(points, i, j)) {
                        isCanFull = false
                        break
                    }
                }
            }
        }
        return isCanFull
    }

    private fun isOutHorizontal(pointX: Int): Boolean {
        return pointX <= mMaxXPointCount
    }

    private fun isOutVertical(pointY: Int): Boolean {
        return pointY <= mMaxYPointCount
    }

    private fun isCanFull(point: Array<IntArray>?, pointX: Int, pointY: Int): Boolean {
        return pointX < mMaxXPointCount && pointY < mMaxYPointCount && point!![pointX][pointY] == 0
    }

    fun random() {
        mPoints?.forEach { row -> row.fill(0) }
        drawPointList.clear()
        invalidate()
    }

    inner class DrawPoint(val pointX: Int, val pointY: Int, val label: String, val widget: Int) {
        fun draw(canvas: Canvas) {
            mTextPaint.textSize = (mMinFontSize * widget - 8 * widget).toFloat()
            mTextPaint.color = colors[(Math.random() * colors.size).toInt()]
            Log.e(TAG, "$widget-$label-$pointX-$pointY")
            canvas.drawText(label, (pointX * mMinTextWidth + 4 * widget).toFloat(), ((pointY + widget) * mMinTextHeight - 4 * widget).toFloat(), mTextPaint)
            mTextPaint.style = Paint.Style.FILL
        }
    }

    fun setWords(words: List<String>) {
        keyWords = words
        words.forEach {
            mMaxLength = maxOf(mMaxLength, it.length)
            mMinLength = minOf(mMinLength, it.length)
        }
        drawPointList.clear()
        invalidate()
    }
}