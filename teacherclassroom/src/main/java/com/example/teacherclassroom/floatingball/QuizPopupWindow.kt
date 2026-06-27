package com.example.teacherclassroom.floatingball

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.PopupWindow
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.teacherclassroom.R
import com.example.teacherclassroom.comment.CommentAdapter

class QuizPopupWindow(context: Context, private val anchorView: View) : PopupWindow() {

    private val windowManager: WindowManager =
        context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var contentView: View
    private val windowParams: WindowManager.LayoutParams

    private lateinit var postQuizListener: OnPostQuizListener
    private var option1: EditText
    private var option2: EditText
    private var option3: EditText
    private var option4: EditText
    private var quizContent: EditText
    private var quizAnswer: EditText

    private lateinit var adapter:QuizResultAdapter

    init {
        val inflater = LayoutInflater.from(context)
        contentView = inflater.inflate(R.layout.quizwindow, null)

        contentView.findViewById<ImageView>(R.id.iv_PostQuizClose).setOnClickListener {
            dismiss()
        }

        quizContent = contentView.findViewById(R.id.ed_InputQuizContent)
        quizAnswer = contentView.findViewById(R.id.ed_InputAnswer)
        option1 = contentView.findViewById(R.id.ed_InputOptions1)
        option2 = contentView.findViewById(R.id.ed_InputOptions2)
        option3 = contentView.findViewById(R.id.ed_InputOptions3)
        option4 = contentView.findViewById(R.id.ed_InputOptions4)

        contentView.findViewById<ImageView>(R.id.iv_PostQuiz).setOnClickListener {
            postQuizListener.OnPostQuiz(
                quizContent.text.toString(),
                quizAnswer.text.toString(),
                option1.text.toString(),
                option2.text.toString(),
                option3.text.toString(),
                option4.text.toString()
            )

            dismiss()

        }



        // 设置 PopupWindow
        this.contentView = contentView
        width = 250.dpToPx(context) // 设置宽度为250dp
        height = WindowManager.LayoutParams.WRAP_CONTENT
        isFocusable = true
        isOutsideTouchable = true
        update()

        // 初始化 windowParams
        windowParams = WindowManager.LayoutParams(
            250.dpToPx(context), // 设置宽度为250dp
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM,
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
            "screenWidth: ${screenWidth}, screenHeight: ${screenHeight}"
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

//        // 强制显示键盘
//        contentView.post {
//            val inputMethodManager = contentView.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
//            inputMethodManager.toggleSoftInput(InputMethodManager.SHOW_FORCED, InputMethodManager.HIDE_IMPLICIT_ONLY)
//        }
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

    }

    fun setMultipleChoice(options: List<String>) {

    }
    interface OnPostQuizListener {
        fun OnPostQuiz(
            QuizContent: String?,
            QuizAnswer: String,
            option1: String?,
            option2: String?,
            option3: String?,
            option4: String?
        )
    }

    fun setOnPostQuizListener(listener: OnPostQuizListener) {
        postQuizListener = listener
    }

}
