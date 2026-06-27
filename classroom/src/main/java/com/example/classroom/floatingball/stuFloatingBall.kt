package com.example.classroom.floatingball

import android.animation.Animator
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.content.Context
import android.os.Build
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.animation.addListener
import com.example.classroom.R
import com.example.classroom.activity.ClassroomActivity

class stuFloatingBall @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private var lastX = 0f
    private var lastY = 0f
    private var isMoving = false
    private lateinit var parentView: View
    private lateinit var draggablePopupWindow: stuQuizPopupWindow
    private lateinit var stuCheckInPopupWindow: stuCheckInPopupWindow
    private lateinit var stuVotePopupWindow: stuVotePopupWindow
    private var newVisibility: Int? = null

    private var translationX1 = PropertyValuesHolder.ofFloat("translationX", -100f, 0f)
    private var translationX2 = PropertyValuesHolder.ofFloat("translationX", 100f, 0f)
    private var translationY = PropertyValuesHolder.ofFloat("translationY", -100f, 0f)
    private var scaleX = PropertyValuesHolder.ofFloat("scaleX", 0f, 1f)
    private var scaleY = PropertyValuesHolder.ofFloat("scaleY", 0f, 1f)
    private var alpha = PropertyValuesHolder.ofFloat("alpha", 0f, 1f)
    private lateinit var tor1:ObjectAnimator
    private lateinit var tor2:ObjectAnimator
    private lateinit var tor3:ObjectAnimator

    init {
        inflate(context, R.layout.stufloating_ball, this)
        setupListeners()
    }

    fun attachToParent(parentView: View) {
        this.parentView = parentView

        draggablePopupWindow = stuQuizPopupWindow(context, this)
        draggablePopupWindow.setOnSubmitAnswerListener(object :
            stuQuizPopupWindow.OnSubmitAnswerListener {
            override fun OnSubmitAnswer(selectedAnswer: String?) {
                if (context is ClassroomActivity) {
                    (context as ClassroomActivity).submitQuizAnswer(selectedAnswer)
                }
            }
        })
        stuCheckInPopupWindow = stuCheckInPopupWindow(context, this)
        stuCheckInPopupWindow.setOnCheckInSubmitListener(object :
            stuCheckInPopupWindow.OnCheckInSubmitListener {
            override fun onCheckInSubmit() {
                if (context is ClassroomActivity) {
                    (context as ClassroomActivity).onCheckInSubmit()
                }
            }
        })

        stuVotePopupWindow = stuVotePopupWindow(context, this)
        stuVotePopupWindow.setOnVoteAgreeListener(object : stuVotePopupWindow.OnVoteAgreeListener {
            override fun onAgree() {
                if (context is ClassroomActivity) {
                    (context as ClassroomActivity).onAgree()
                }
            }
        })


    }


    fun setCheckInContent(teacherName: String, checkInText: String) {
        stuCheckInPopupWindow.setCheckInContent(teacherName, checkInText)
    }

    fun setQuizContent(quiztype: String, quizcontent: String) {
        draggablePopupWindow.setQuizContent(quiztype, quizcontent)
    }

    fun setMultipleChoice(options: List<String>) {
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
                        layoutParams.leftMargin = (layoutParams.leftMargin + dx.toInt()).coerceIn(
                            0,
                            parentView.width - view.width
                        )
                        layoutParams.topMargin = (layoutParams.topMargin + dy.toInt()).coerceIn(
                            0,
                            parentView.height - view.height
                        )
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
//            Toast.makeText(context, "Check In 点击", Toast.LENGTH_SHORT).show()
            toggleButtonsVisibility()
            stuCheckInPopupWindow.show()
        }

        findViewById<View>(R.id.iv_record).setOnClickListener {
//            Toast.makeText(context, "Record 点击", Toast.LENGTH_SHORT).show()
            // 在这里添加具体的点击处理逻辑
            toggleButtonsVisibility()
            stuVotePopupWindow.show()
        }

        findViewById<View>(R.id.iv_quiz).setOnClickListener {
//            Toast.makeText(context, "Quiz 点击", Toast.LENGTH_SHORT).show()
            toggleButtonsVisibility()
            draggablePopupWindow.show()
        }
    }

    private fun toggleButtonsVisibility() {
        val floatingBall = findViewById<ImageView>(R.id.iv_floating_ball)
        val buttons = listOf(
            findViewById<View>(R.id.iv_CheckIn),
            findViewById<View>(R.id.iv_record),
            findViewById<View>(R.id.iv_quiz)
        )
        if (buttons[0].visibility == View.VISIBLE) {
            floatingBall.setImageResource(R.drawable.floatingball_normal)
            // 创建 AnimatorSet
            val reverseAnimatorSet = AnimatorSet()
            reverseAnimatorSet.playTogether(tor1, tor2, tor3) // 播放所有动画
            // 设置动画结束监听器
            reverseAnimatorSet.addListener(object : Animator.AnimatorListener {
                override fun onAnimationStart(p0: Animator) {
                    Log.e("???", "onAnimationStart: 1")
                }
                override fun onAnimationEnd(p0: Animator) {
                    newVisibility = View.GONE
                    buttons.forEach { it.visibility = newVisibility as Int }

                    Log.e("???", "onAnimationEnd: 2")
                }
                override fun onAnimationCancel(p0: Animator) {
                }
                override fun onAnimationRepeat(p0: Animator) {
                }
            })
            //版本比较
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                reverseAnimatorSet.reverse()
            }
        } else {
            newVisibility = View.VISIBLE
            floatingBall.setImageResource(R.drawable.floating_pressed)
            tor1 = ObjectAnimator.ofPropertyValuesHolder(buttons[0], translationX2, scaleX, scaleY, alpha)
            tor1.setDuration(300)
            tor1.start()
            tor2 = ObjectAnimator.ofPropertyValuesHolder(buttons[1], translationY, scaleX, scaleY, alpha)
            tor2.setDuration(300)
            tor2.start()
            tor3 = ObjectAnimator.ofPropertyValuesHolder(buttons[2], translationX1, scaleX, scaleY, alpha)
            tor3.setDuration(300)
            tor3.start()
            buttons.forEach { it.visibility = newVisibility as Int }

        }
    }

}
