package org.jxxy.debug.defItems

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View

class TransparentToWhiteView2 @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // 创建一个从透明到白色的线性渐变
        val shader = LinearGradient(
            0f, 0f, 0f, height *2 / 3f, // 渐变的结束位置在View的中间
            Color.TRANSPARENT, Color.parseColor("#DBE9FD"),
            Shader.TileMode.CLAMP
        )
        paint.shader = shader

        // 绘制渐变部分（上半部分）
        canvas.drawRect(0f, 0f, width.toFloat(), height * 2/ 3f, paint)

        // 下半部分直接填充白色
        paint.shader = null
        paint.color = Color.parseColor("#DBE9FD")
        canvas.drawRect(0f, height * 2/ 3f, width.toFloat(), height.toFloat(), paint)
    }
}