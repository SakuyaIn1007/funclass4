package com.example.group.utils

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import com.example.group.R

class CustomCheckBox @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : RelativeLayout(context, attrs, defStyleAttr) {

    private val checkBox: CheckBox
    private val imageViewAvatar: ImageView
    private val textViewName: TextView

    init {
        // Inflate the custom layout
        LayoutInflater.from(context).inflate(R.layout.custom_checkbox, this, true)
        checkBox = findViewById(R.id.checkBox)
        imageViewAvatar = findViewById(R.id.imageViewAvatar)
        textViewName = findViewById(R.id.textViewName)

        // Optional: Add custom logic here, e.g., listeners or styling
    }

    // Method to set the avatar image
    fun setAvatarImage(resId: Int) {
        imageViewAvatar.setImageResource(resId)
    }

    // Method to set the name text
    fun setName(name: String) {
        textViewName.text = name
    }

    // Method to get the checkBox checked status
    fun isChecked(): Boolean = checkBox.isChecked

    // Method to set the checkBox checked status
    fun setChecked(checked: Boolean) {
        checkBox.isChecked = checked
    }
}
