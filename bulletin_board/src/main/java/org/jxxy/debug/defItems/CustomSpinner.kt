package org.jxxy.debug.defItems
import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.widget.Spinner
import androidx.appcompat.widget.AppCompatSpinner

class CustomSpinner @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatSpinner(context, attrs, defStyleAttr) {

    private var onSpinnerStateChangedListener: OnSpinnerStateChangedListener? = null

    init {
        setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    onSpinnerStateChangedListener?.onSpinnerStateChanged(true)
                }
            }
            false
        }

        setOnFocusChangeListener { _, hasFocus ->
            onSpinnerStateChangedListener?.onSpinnerStateChanged(hasFocus)
        }
    }

    fun setOnSpinnerStateChangedListener(listener: OnSpinnerStateChangedListener) {
        this.onSpinnerStateChangedListener = listener
    }

    interface OnSpinnerStateChangedListener {
        fun onSpinnerStateChanged(isOpen: Boolean)
    }
}
