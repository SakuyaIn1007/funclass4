package com.example.classroom.popupwindow

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupWindow
import com.example.classroom.R
import com.example.classroom.activity.ClassroomActivity

class CustomPopupWindow(private val context: Context, private val anchorView: View) {

    private var popupWindow: PopupWindow? = null
    var onRaiseHandClickListener: OnRaiseHandClickListener? = null
    var onMarkClickListener :OnMarkClickListener?=null
    var onExitClickListener :OnExitClickListener?=null
    var onBoardClickListener:OnBoardClickListener?=null
    var onBookClickListener:OnBookClickListener?=null
    var onNoteClickListener:OnNoteClickListener?=null

    fun show() {
        val inflater: LayoutInflater = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val popupView: View = inflater.inflate(R.layout.popup_window, null)

        popupView.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
        val popupWidth = popupView.measuredWidth

        popupWindow = PopupWindow(
            popupView,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        ).apply {
            isTouchable = true
            isFocusable = true
            isOutsideTouchable = true
        }

        popupWindow?.height = 80.dpToPx()

        popupView.findViewById<View>(R.id.iv_exit).setOnClickListener {
            onExitClickListener?.onExitClicked()
        }

        popupView.findViewById<View>(R.id.iv_mark).setOnClickListener {
            onMarkClickListener?.onMarkClicked()
        }

        popupView.findViewById<View>(R.id.iv_raisehand).setOnClickListener {
            onRaiseHandClickListener?.onRaiseHandClicked()
        }

        popupView.findViewById<View>(R.id.iv_board).setOnClickListener {
            onBoardClickListener?.onBoardClicked()
        }

        popupView.findViewById<View>(R.id.iv_book).setOnClickListener {
            onBookClickListener?.onBookClicked()
        }

        popupView.findViewById<View>(R.id.iv_note).setOnClickListener {
            onNoteClickListener?.onNoteClicked()
        }
        // 计算anchorView的位置
        val location = IntArray(2)
        anchorView.getLocationOnScreen(location)
        val anchorX = location[0]
        val anchorY = location[1]

        // 计算PopupWindow应该显示的位置
        val offsetX = (anchorView.width / 2) - (popupWidth / 2)

        popupWindow?.showAsDropDown(anchorView, offsetX, -anchorView.height)
    }

    private fun Int.dpToPx(): Int {
        return (this * context.resources.displayMetrics.density).toInt()
    }

    fun dismiss() {
        popupWindow?.dismiss()
    }

    fun isShowing(): Boolean {
        return popupWindow?.isShowing ?: false
    }

    interface OnRaiseHandClickListener {
        fun onRaiseHandClicked()
    }

    interface OnMarkClickListener{
        fun onMarkClicked()
    }

    interface OnExitClickListener{
        fun onExitClicked()
    }

    interface OnBoardClickListener{
        fun onBoardClicked()
    }

    interface OnBookClickListener{
        fun onBookClicked()
    }

    interface OnNoteClickListener{
        fun onNoteClicked()
    }


    private fun navigateToMainActivity() {
        val intent = Intent(context, ClassroomActivity::class.java)
        context.startActivity(intent)
    }
}
