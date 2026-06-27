package com.example.interactiveboard

import android.app.AlertDialog
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import android.widget.EditText
import android.widget.ImageView

class InfiniteCanvasView(context: Context, attrs: AttributeSet) : View(context, attrs) {

    interface OnModeChangeListener {
        fun onMoveModeChanged(isMoveMode: Boolean)
    }

    private var isTextBoxMode = false
    private val texts = mutableListOf<Pair<String, Pair<Float, Float>>>()

    private var currentShape: Shape? = null
    private var isDrawingShape = false
    private var isDrawingPen = false
    private var currentX: Float = 0f
    private var currentY: Float = 0f


    private var modeChangeListener: OnModeChangeListener? = null

    private val pathsWithPaints = mutableListOf<PathWithPaint>()
    private var currentPath: Path = Path()
    private var currentPaint: Paint = Paint().apply {
        color = Color.BLACK
        style = Paint.Style.STROKE
        strokeWidth = 5f
        isAntiAlias = true
    }


    private var ShapePaint: Paint = Paint().apply {
        color = Color.BLACK
        style = Paint.Style.STROKE
        strokeWidth = 5f
        isAntiAlias = true
    }

    private val gridPaint = Paint().apply {
        color = Color.LTGRAY
        style = Paint.Style.STROKE
        strokeWidth = 1f
    }

    private val textPaint = Paint().apply {
        color = Color.BLACK
        textSize = 50f
        isAntiAlias = true
    }

    private var scaleFactor = 1.0f
    private val scaleGestureDetector = ScaleGestureDetector(context, ScaleListener())

    private var lastTouchX = 0f
    private var lastTouchY = 0f
    private var posX = 0f
    private var posY = 0f

    private var isMoveMode = true
    private var isEraserMode = false
    private var clearFlag = true

    init {
        pathsWithPaints.add(PathWithPaint(currentPath, currentPaint))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.save()
        canvas.translate(posX, posY)
        canvas.scale(scaleFactor, scaleFactor)
        drawGrid(canvas)

        for (pathWithPaint in pathsWithPaints) {
            canvas.drawPath(pathWithPaint.path, pathWithPaint.paint)
        }

        if (isDrawingShape && clearFlag) {
            Log.d("hshsa", "onDraw: $currentShape")
            when (currentShape) {
                Shape.RECTANGLE -> drawRectangle(canvas)
                Shape.TRIANGLE -> drawTriangle(canvas)
                Shape.CIRCLE -> drawCircle(canvas)
                else -> {}
            }
        }

        for ((text, position) in texts) {
            canvas.drawText(text, position.first, position.second, textPaint)
        }

        canvas.restore()
    }

    private fun drawRectangle(canvas: Canvas) {
        val paint = Paint(ShapePaint)
        canvas.drawRect(
            Math.min(lastTouchX, currentX) / scaleFactor - posX / scaleFactor,
            Math.min(lastTouchY, currentY) / scaleFactor - posY / scaleFactor,
            Math.max(lastTouchX, currentX) / scaleFactor - posX / scaleFactor,
            Math.max(lastTouchY, currentY) / scaleFactor - posY / scaleFactor,
            paint
        )
    }

    private fun drawTriangle(canvas: Canvas) {
        val paint = Paint(ShapePaint)
        val path = Path()
        path.moveTo(
            (lastTouchX / scaleFactor - posX / scaleFactor + currentX / scaleFactor - posX / scaleFactor) / 2,
            lastTouchY / scaleFactor - posY / scaleFactor
        )
        path.lineTo(
            lastTouchX / scaleFactor - posX / scaleFactor,
            currentY / scaleFactor - posY / scaleFactor
        )
        path.lineTo(
            currentX / scaleFactor - posX / scaleFactor,
            currentY / scaleFactor - posY / scaleFactor
        )
        path.close()
        canvas.drawPath(path, paint)
        Log.d("scxas", "onTouchEvent: kaoakao")
    }

    private fun drawCircle(canvas: Canvas) {
        val paint = Paint(ShapePaint)
        val radius = Math.sqrt(
            Math.pow(
                (currentX - lastTouchX).toDouble(),
                2.0
            ) + Math.pow((currentY - lastTouchY).toDouble(), 2.0)
        ).toFloat() / scaleFactor
        canvas.drawCircle(
            lastTouchX / scaleFactor - posX / scaleFactor,
            lastTouchY / scaleFactor - posY / scaleFactor,
            radius,
            paint
        )
    }

    private fun drawGrid(canvas: Canvas) {
        val step = 50f // grid cell size
        val width = width.toFloat() / scaleFactor
        val height = height.toFloat() / scaleFactor

        val startX = (-posX / scaleFactor).toInt() - (width / 2).toInt()
        val endX = (width + (-posX / scaleFactor)).toInt() + (width / 2).toInt()
        val startY = (-posY / scaleFactor).toInt() - (height / 2).toInt()
        val endY = (height + (-posY / scaleFactor)).toInt() + (height / 2).toInt()

        var i = startX
        while (i <= endX) {
            canvas.drawLine(i * step, startY * step, i * step, endY * step, gridPaint)
            i++
        }

        var j = startY
        while (j <= endY) {
            canvas.drawLine(startX * step, j * step, endX * step, j * step, gridPaint)
            j++
        }
    }


    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleGestureDetector.onTouchEvent(event)
        Log.d("aaaa", "onTouchEvent: $isMoveMode")
        if (isMoveMode) {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    lastTouchX = event.x
                    lastTouchY = event.y
                }

                MotionEvent.ACTION_MOVE -> {
                    if (!scaleGestureDetector.isInProgress) {
                        val dx = event.x - lastTouchX
                        val dy = event.y - lastTouchY
                        posX += dx
                        posY += dy
                        lastTouchX = event.x
                        lastTouchY = event.y
                        invalidate()
                    }
                }
            }
        } else if (isEraserMode) {
            Log.d("scxas", "onTouchEvent: kaoakao")
            when (event.action) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                    erasePath(
                        event.x / scaleFactor - posX / scaleFactor,
                        event.y / scaleFactor - posY / scaleFactor
                    )
                    invalidate()
                }
            }
        } else if (isTextBoxMode) {
            if (event.action == MotionEvent.ACTION_DOWN) {
                showTextInputDialog(event.x, event.y)
            }
        } else {
            Log.d("scxas", "onTouchEvent: kaoakao")
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    clearFlag = true
                    lastTouchX = event.x
                    lastTouchY = event.y
                    currentX = event.x
                    currentY = event.y
                    if (isDrawingShape) {
                    } else {
                        currentPath.moveTo(
                            event.x / scaleFactor - posX / scaleFactor,
                            event.y / scaleFactor - posY / scaleFactor
                        )
                    }
                    // 刷新视图
                    invalidate()
                }

                MotionEvent.ACTION_MOVE -> {
                    currentX = event.x
                    currentY = event.y
                    if (isDrawingShape) invalidate()
                    else currentPath.lineTo(
                        event.x / scaleFactor - posX / scaleFactor,
                        event.y / scaleFactor - posY / scaleFactor
                    )
                    invalidate()
                }

                MotionEvent.ACTION_UP -> {
                    Log.d("scxas", "onTouchEvent: kaoakao")
                    currentX = event.x
                    currentY = event.y
                    if (isDrawingShape) {
                        Log.d("asasdd", "onTouchEvent: $currentShape")
                        when (currentShape) {
                            Shape.RECTANGLE -> drawRectangleToPath()
                            Shape.TRIANGLE -> drawTriangleToPath()
                            Shape.CIRCLE -> drawCircleToPath()
                            else -> {}

                        }
                        isDrawingShape = true
                    } else {
                        currentPath.lineTo(
                            event.x / scaleFactor - posX / scaleFactor,
                            event.y / scaleFactor - posY / scaleFactor
                        )
                        invalidate()

                        currentPath = Path()
                        currentPaint = Paint(currentPaint)
                        pathsWithPaints.add(PathWithPaint(currentPath, currentPaint))
                    }
                }
            }
        }

        return true
    }

    private fun showTextInputDialog(x: Float, y: Float) {
        val editText = EditText(context)
        val dialog = AlertDialog.Builder(context)
            .setTitle("输入文字")
            .setView(editText)
            .setPositiveButton("确定") { _, _ ->
                val text = editText.text.toString()
                if (text.isNotBlank()) {
                    val textX = (x - posX) / scaleFactor
                    val textY = (y - posY) / scaleFactor
                    texts.add(text to (textX to textY))
                    invalidate()
                }
            }
            .setNegativeButton("取消", null)
            .create()
        dialog.show()
    }




    private fun drawRectangleToPath() {
        val path = Path()
        path.addRect(
            Math.min(lastTouchX, currentX) / scaleFactor - posX / scaleFactor,
            Math.min(lastTouchY, currentY) / scaleFactor - posY / scaleFactor,
            Math.max(lastTouchX, currentX) / scaleFactor - posX / scaleFactor,
            Math.max(lastTouchY, currentY) / scaleFactor - posY / scaleFactor,
            Path.Direction.CW
        )
        pathsWithPaints.add(PathWithPaint(path, Paint(ShapePaint)))
        Log.d("sajd", "drawRectangleToPath: $path")
        invalidate()
    }

    private fun drawTriangleToPath() {
        val path = Path()
        path.moveTo(
            (lastTouchX / scaleFactor - posX / scaleFactor + currentX / scaleFactor - posX / scaleFactor) / 2,
            lastTouchY / scaleFactor - posY / scaleFactor
        )
        path.lineTo(
            lastTouchX / scaleFactor - posX / scaleFactor,
            currentY / scaleFactor - posY / scaleFactor
        )
        path.lineTo(
            currentX / scaleFactor - posX / scaleFactor,
            currentY / scaleFactor - posY / scaleFactor
        )
        path.close()
        pathsWithPaints.add(PathWithPaint(path, Paint(ShapePaint)))
        invalidate()
    }

    private fun drawCircleToPath() {
        val path = Path()
        val radius = Math.sqrt(
            Math.pow(
                (currentX - lastTouchX).toDouble(),
                2.0
            ) + Math.pow((currentY - lastTouchY).toDouble(), 2.0)
        ).toFloat() / scaleFactor
        path.addCircle(
            lastTouchX / scaleFactor - posX / scaleFactor,
            lastTouchY / scaleFactor - posY / scaleFactor,
            radius,
            Path.Direction.CW
        )
        pathsWithPaints.add(PathWithPaint(path, Paint(ShapePaint)))
        invalidate()
    }

    fun setShapeMode(shape: Shape?) {
        currentShape = shape
        isDrawingShape = shape != null
        isDrawingPen = false
        isEraserMode = false
        isTextBoxMode = false
    }

    private fun erasePath(x: Float, y: Float) {
        clearFlag = false
        val iterator = pathsWithPaints.iterator()
        while (iterator.hasNext()) {
            val pathWithPaint = iterator.next()
            val pathMeasure = PathMeasure(pathWithPaint.path, false)
            val pos = FloatArray(2)
            val tangent = FloatArray(2)
            var distance = 0f
            while (distance < pathMeasure.length) {
                pathMeasure.getPosTan(distance, pos, tangent)
                if (Math.abs(x - pos[0]) < 20 && Math.abs(y - pos[1]) < 20) {
                    iterator.remove()
                    break
                }
                distance += 1f
            }
        }

        val textIterator = texts.iterator()
        while (textIterator.hasNext()) {
            val (text, position) = textIterator.next()
            val textX = position.first
            val textY = position.second
            if (Math.abs(x - textX) < 20 && Math.abs(y - textY) < 20) {
                textIterator.remove()
                break
            }
        }
    }

    private inner class ScaleListener : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(detector: ScaleGestureDetector): Boolean {
            if (isMoveMode) {
                scaleFactor *= detector.scaleFactor
                scaleFactor = 0.1f.coerceAtLeast(scaleFactor.coerceAtMost(5.0f))
                invalidate()
                return true
            }
            return false
        }
    }


    fun setMoveMode(moveMode: Boolean) {
        isMoveMode = moveMode
        modeChangeListener?.onMoveModeChanged(isMoveMode)
        if (moveMode == true) {
            isDrawingShape = false
        }
    }

    fun setOnModeChangeListener(listener: OnModeChangeListener) {
        modeChangeListener = listener
    }

    fun setEraserMode(eraserMode: Boolean) {
        isEraserMode = eraserMode
    }

    fun setBrushSize(size: Float) {
        currentPaint.strokeWidth = size
    }


    private var isPencilMode = true

    fun isPencilMode(): Boolean {
        return isPencilMode
    }

    fun setPaintMode(isPencil: Boolean) {
        isEraserMode = false
        isPencilMode = isPencil
        isTextBoxMode = false
        // 根据模式设置不同的画笔属性
        if (isPencil) {
            currentPaint.color = Color.BLACK
        } else {
            currentPaint.color = Color.YELLOW
            currentPaint.alpha = 128
        }
        isDrawingShape = false
        isDrawingPen = true
    }

    fun clearCanvas() {
        clearFlag = false
        pathsWithPaints.clear()
        texts.clear()
        currentPath = Path()
        currentPaint = Paint(currentPaint)
        pathsWithPaints.add(PathWithPaint(currentPath, currentPaint))
        invalidate()
    }
    fun setTextBoxMode(textBoxMode: Boolean) {
        isTextBoxMode = textBoxMode
        isDrawingShape = false
        isDrawingPen = false
        isEraserMode = false
    }


    // 数据类，用于存储路径和画笔属性
    data class PathWithPaint(val path: Path, val paint: Paint)
}
