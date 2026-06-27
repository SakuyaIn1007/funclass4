package com.example.teacherclassroom.popupwindow

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupWindow
import com.example.teacherclassroom.R

class CustomPopupWindow(private val context: Context, private val anchorView: View) {

    private var popupWindow: PopupWindow? = null
    var onExitClickListener :OnExitClickListener?=null
    var onEndClassClickListener :OnEndClassListener?=null

    fun show() {
        val inflater: LayoutInflater = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val popupView: View = inflater.inflate(R.layout.popup_window, null)

        popupWindow = PopupWindow(
            popupView,
            anchorView.width,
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

        popupView.findViewById<View>(R.id.iv_endclass).setOnClickListener {
            onExitClickListener?.onExitClicked()
        }



        popupWindow?.showAsDropDown(anchorView, 0, -anchorView.height)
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

    interface OnExitClickListener{
        fun onExitClicked()
    }

    interface OnEndClassListener{
        fun onEndClassClicked()
    }


}
