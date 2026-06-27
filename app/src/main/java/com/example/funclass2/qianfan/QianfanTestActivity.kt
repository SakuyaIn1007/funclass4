package com.example.funclass2.qianfan

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.funclass2.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

class QianfanTestActivity : AppCompatActivity() {
    private val TAG = "aaa"
    private lateinit var result: String
    private lateinit var userMessage: String
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 创建 QianfanModel 实例
        val qianfanModel = QianfanModel()

        // 使用协程启动异步操作
        lifecycleScope.launch {
                // 调用 main 函数并获取结果
//                userMessage = "你好，你叫什么名字"
//                result = qianfanModel.main(userMessage)
//                Log.e(TAG, "response："+result )
//
//                result = qianfanModel.main("你可以做什么")
//                Log.e(TAG, "response："+result )
//
//                result = qianfanModel.main("讲个小故事")
//                Log.e(TAG, "response："+result )

                userMessage = "你可以写一篇800字的观长津湖有感吗"
                result = qianfanModel.main(userMessage)
                Log.e(TAG, result)

                withContext(Dispatchers.Main) {
                    // 切换回主线程更新 UI
                }
        }

    }
}