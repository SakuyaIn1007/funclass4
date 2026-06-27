package com.example.bookresources

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity

open class BaseWhiteActivity: AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        init()
    }

    private fun init(){
        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION // 隐藏导航栏
//                        or View.SYSTEM_UI_FLAG_FULLSCREEN // 隐藏状态栏
//                        or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR//深色
                        or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY//即使交互之后，也不会消除
                )
        window.addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION)
        window.statusBarColor = Color.TRANSPARENT
    }
}