package com.example.teacherclassroom.floatingball

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.Toast
import com.example.teacherclassroom.R
import com.example.teacherclassroom.activity.TeacherClassroomActivity

class FloatingBall @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private var lastX = 0f
    private var lastY = 0f
    private var isMoving = false
    private lateinit var parentView: View
    private lateinit var draggablePopupWindow: QuizPopupWindow
    private lateinit var checkInPopupWindow: CheckInPopupWindow

    init {
        inflate(context, R.layout.floating_ball, this)
        setupListeners()
    }

    fun attachToParent(parentView: View) {
        this.parentView = parentView

        draggablePopupWindow = QuizPopupWindow(context, this)
        draggablePopupWindow.setOnPostQuizListener(object :QuizPopupWindow.OnPostQuizListener{
            override fun OnPostQuiz(QuizContent:String?,QuizAnswer:String,option1: String?,option2: String?,option3: String?,option4: String?){
                if (context is TeacherClassroomActivity) {
                    (context as TeacherClassroomActivity).PostQuizToStudent(QuizContent,QuizAnswer,option1,option2,option3,option4)
                }
            }
        })
        checkInPopupWindow = CheckInPopupWindow(context, this)
        checkInPopupWindow.setOnCheckInSubmitListener(object : CheckInPopupWindow.OnCheckInPostListener {
            override fun onCheckInPost() {
                if (context is TeacherClassroomActivity) {
                    (context as TeacherClassroomActivity).onCheckInPost()
                }
            }
        })
    }


    fun setCheckInContent(CheckInStudentName: String, checkInText: String) {
        checkInPopupWindow.setCheckInContent(CheckInStudentName, checkInText)
    }

    fun setQuizContent(quiztype: String, quizcontent: String ){
        draggablePopupWindow.setQuizContent(quiztype,quizcontent)
    }


    fun setMultipleChoice(options : List<String>){
        draggablePopupWindow.setMultipleChoice(options)
    }


    private fun setupListeners() {
        findViewById<View>(R.id.iv_floating_ball).setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    lastX = event.rawX
                    lastY = event.rawY
                    isMoving = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - lastX
                    val dy = event.rawY - lastY
                    if (Math.abs(dx) > 5 || Math.abs(dy) > 5) {
                        isMoving = true
                        val layoutParams = view.layoutParams as MarginLayoutParams
                        layoutParams.leftMargin = (layoutParams.leftMargin + dx.toInt()).coerceIn(0, parentView.width - view.width)
                        layoutParams.topMargin = (layoutParams.topMargin + dy.toInt()).coerceIn(0, parentView.height - view.height)
                        view.layoutParams = layoutParams
                        lastX = event.rawX
                        lastY = event.rawY
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!isMoving) {
                        toggleButtonsVisibility()
                    }
                    true
                }
                else -> false
            }
        }

        findViewById<View>(R.id.iv_CheckIn).setOnClickListener {
            Toast.makeText(context, "Check In 点击", Toast.LENGTH_SHORT).show()
            checkInPopupWindow.show()
        }

        findViewById<View>(R.id.iv_record).setOnClickListener {
            Toast.makeText(context, "Record 点击", Toast.LENGTH_SHORT).show()
            // 在这里添加具体的点击处理逻辑
        }

        findViewById<View>(R.id.iv_quiz).setOnClickListener {
            Toast.makeText(context, "Quiz 点击", Toast.LENGTH_SHORT).show()

            draggablePopupWindow.show()
        }
    }

    private fun toggleButtonsVisibility() {
        val buttons = listOf(
            findViewById<View>(R.id.iv_CheckIn),
            findViewById<View>(R.id.iv_record),
            findViewById<View>(R.id.iv_quiz)
        )
        val newVisibility = if (buttons[0].visibility == View.VISIBLE) View.GONE else View.VISIBLE
        buttons.forEach { it.visibility = newVisibility }
    }
}
