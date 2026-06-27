package com.example.classroom.floatingball

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.PopupWindow
import android.widget.RadioButton
import android.widget.TextView
import com.example.classroom.R


class stuQuizPopupWindow(context: Context, private val anchorView: View) : PopupWindow() {

    private val windowManager: WindowManager =
        context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var contentView: View
    private val windowParams: WindowManager.LayoutParams
    private val quiztype: TextView
    private val quizcontent: TextView
    private val radioButtons: List<RadioButton>
    private var selectedAnswer: String? = null
    private lateinit var quizSubmitAnswerListener : OnSubmitAnswerListener

    init {
        val inflater = LayoutInflater.from(context)
        contentView = inflater.inflate(R.layout.stuquizwindow, null)
        quiztype = contentView.findViewById(R.id.tv_QuizType)
        quizcontent = contentView.findViewById(R.id.tv_QuizContent)

        radioButtons = listOf(
            contentView.findViewById<RadioButton>(R.id.rb_QuizOption1),
            contentView.findViewById<RadioButton>(R.id.rb_QuizOption2),
            contentView.findViewById<RadioButton>(R.id.rb_QuizOption3),
            contentView.findViewById<RadioButton>(R.id.rb_QuizOption4)
        )

        contentView.findViewById<ImageView>(R.id.iv_QuizClose).setOnClickListener {
            dismiss()
        }

        contentView.findViewById<ImageView>(R.id.iv_submit).setOnClickListener {
            quizSubmitAnswerListener.OnSubmitAnswer(selectedAnswer)
            dismiss()
        }

        // 设置 PopupWindow
        this.contentView = contentView
        width = 250.dpToPx(context) // 设置宽度为250dp
        height = WindowManager.LayoutParams.WRAP_CONTENT
        isFocusable = true
        isOutsideTouchable = true

        // 初始化 windowParams
        windowParams = WindowManager.LayoutParams(
            250.dpToPx(context), // 设置宽度为250dp
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )

        // 设置初始位置
        windowParams.x = 0
        windowParams.y = 0

        // 处理拖动事件
        contentView.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    lastX = event.rawX
                    lastY = event.rawY
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - lastX).toInt()
                    val dy = (event.rawY - lastY).toInt()
                    updatePosition(dx, dy)
                    lastX = event.rawX
                    lastY = event.rawY
                    true
                }

                else -> false
            }
        }
    }

    private var lastX = -1080f
    private var lastY = -380f

    private fun updatePosition(dx: Int, dy: Int) {
        // 更新窗口位置
        windowParams.x += dx
        windowParams.y += dy

        // 获取屏幕尺寸
        val displayMetrics = android.util.DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(displayMetrics)
        val screenWidth = displayMetrics.widthPixels
        val screenHeight = displayMetrics.heightPixels

        Log.d(
            "DraggablePopupWindow",
            "screenWidth: ${screenWidth},   screenHeight: ${screenHeight}"
        )

        // 确保窗口位置在屏幕边界内
        // 如有必要，调整以确保窗口完全可见
        windowParams.x = (windowParams.x).coerceIn(-1081, screenWidth - contentView.width)
        windowParams.y = (windowParams.y).coerceIn(-380, screenHeight - contentView.height)

        // 打印当前悬浮窗位置
        Log.d("DraggablePopupWindow", "当前坐标 - x: ${windowParams.x}, y: ${windowParams.y}")

        // 应用新的布局参数
        try {
            windowManager.updateViewLayout(contentView, windowParams)
        } catch (e: Exception) {
            Log.e("DraggablePopupWindow", "更新视图布局时出错", e)
        }
    }

    fun show() {
        // 在默认位置显示悬浮窗
        windowParams.x = -1080
        windowParams.y = -380
        windowManager.addView(contentView, windowParams)
    }

    override fun dismiss() {
        // 从 WindowManager 中移除视图
        try {
            windowManager.removeView(contentView)
        } catch (e: Exception) {
            Log.e("DraggablePopupWindow", "移除视图时出错", e)
        }
    }

    fun Int.dpToPx(context: Context): Int {
        return (this * context.resources.displayMetrics.density).toInt()
    }

    fun setQuizContent(quiztype: String, quizcontent: String) {
        this.quiztype.setText(quiztype)
        this.quizcontent.setText(quizcontent)


    }

    fun setMultipleChoice(options: List<String>){
        radioButtons.forEachIndexed { index, radioButton ->
            if (index < options.size) {
                radioButton.text = options[index]
                radioButton.setOnClickListener {
                    selectedAnswer = options[index].split(".")[0]
                    Log.d("anss", "setMultipleChoice: $selectedAnswer")
                }
            }
        }
    }

    interface OnSubmitAnswerListener{
        fun OnSubmitAnswer(selectedAnswer: String?)
    }
    fun setOnSubmitAnswerListener(listener:OnSubmitAnswerListener){
        quizSubmitAnswerListener=listener
    }


}