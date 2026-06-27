package com.example.classroom.floatingball

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.PopupWindow
import android.widget.TextView
import com.example.classroom.R

class stuCheckInPopupWindow(context: Context, private val anchorView: View) : PopupWindow() {

    private val windowManager: WindowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var contentView: View
    private val windowParams: WindowManager.LayoutParams
    private val checkInTeacherName: TextView
    private val checkInText: TextView
    private lateinit var checkInSubmitListener: OnCheckInSubmitListener


    init {
        val inflater = LayoutInflater.from(context)
        contentView = inflater.inflate(R.layout.stucheckinwindow, null)

        checkInTeacherName = contentView.findViewById(R.id.CheckInTeacherName)
        checkInText = contentView.findViewById(R.id.CheckIn_Text)


        val etDigit1 = contentView.findViewById<EditText>(R.id.et_digit1)
        val etDigit2 = contentView.findViewById<EditText>(R.id.et_digit2)
        val etDigit3 = contentView.findViewById<EditText>(R.id.et_digit3)
        val etDigit4 = contentView.findViewById<EditText>(R.id.et_digit4)

        val digitEditTexts = listOf(etDigit1, etDigit2, etDigit3, etDigit4)

        digitEditTexts.forEachIndexed { index, editText ->
            editText.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    if (s?.length == 1 && index < digitEditTexts.size - 1) {
                        digitEditTexts[index + 1].requestFocus() // 跳到下一个输入框
                    }
                }

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })
        }

        contentView.findViewById<ImageView>(R.id.iv_CheckInClose).setOnClickListener {
            dismiss()
        }

        contentView.findViewById<ImageView>(R.id.iv_submitCheckIn).setOnClickListener {
            checkInSubmitListener.onCheckInSubmit()
            dismiss()
        }




        // 设置 PopupWindow
        this.contentView = contentView
        width = 250.dpToPx(context)
        height = WindowManager.LayoutParams.WRAP_CONTENT
        isFocusable = true
        isOutsideTouchable = true

        // 初始化 windowParams
        windowParams = WindowManager.LayoutParams(
            250.dpToPx(context),
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,  // 设置 flags 使其能够获取焦点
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
    private var lastY = -450f

    private fun updatePosition(dx: Int, dy: Int) {
        // 更新窗口位置
        windowParams.x += dx
        windowParams.y += dy

        // 获取屏幕尺寸
        val displayMetrics = android.util.DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(displayMetrics)
        val screenWidth = displayMetrics.widthPixels
        val screenHeight = displayMetrics.heightPixels

        Log.d("CheckInPopupWindow", "screenWidth: ${screenWidth},   screenHeight: ${screenHeight}")

        // 确保窗口位置在屏幕边界内
        // 如有必要，调整以确保窗口完全可见
        windowParams.x = (windowParams.x).coerceIn(-1081, screenWidth - contentView.width)
        windowParams.y = (windowParams.y).coerceIn(-451, screenHeight - contentView.height)

        // 打印当前悬浮窗位置
        Log.d("CheckInPopupWindow", "当前坐标 - x: ${windowParams.x}, y: ${windowParams.y}")

        // 应用新的布局参数
        try {
            windowManager.updateViewLayout(contentView, windowParams)
        } catch (e: Exception) {
            Log.e("CheckInPopupWindow", "更新视图布局时出错", e)
        }
    }

    fun show() {
        // 在默认位置显示悬浮窗
        windowParams.x = -1080
        windowParams.y = -450
        windowManager.addView(contentView, windowParams)
    }

    override fun dismiss() {
        // 从 WindowManager 中移除视图
        try {
            windowManager.removeView(contentView)
        } catch (e: Exception) {
            Log.e("CheckInPopupWindow", "移除视图时出错", e)
        }
    }



    fun Int.dpToPx(context: Context): Int {
        return (this * context.resources.displayMetrics.density).toInt()
    }

    fun setCheckInContent(teacherName: String, checkInText: String) {
        this.checkInTeacherName.setText(teacherName)
        this.checkInText.setText(checkInText)
    }

    interface OnCheckInSubmitListener {
        fun onCheckInSubmit()
    }

    fun setOnCheckInSubmitListener(listener: OnCheckInSubmitListener) {
        checkInSubmitListener = listener
    }










}
