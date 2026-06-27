package org.jxxy.debug.iconfont

import android.content.Context
import android.graphics.Typeface
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView

class IconFontView
    @JvmOverloads
    constructor(
        context: Context,
        attrs: AttributeSet? = null,
    ) : AppCompatTextView(context, attrs) {
        init {
            val icon: Typeface = Typeface.createFromAsset(context.assets, "iconfont.ttf")
            this.typeface = icon
        }
    }
