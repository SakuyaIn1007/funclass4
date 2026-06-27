package com.example.thelesson

import ClassInfo
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.thelesson.databinding.ActivityTeaLessonBinding
import com.example.thelesson.fragment.FirstFragment
import com.example.thelesson.fragment.InteractiveFragment
import com.example.thelesson.fragment.LiveFragment
import com.example.thelesson.fragment.LuboFragment
import com.google.android.material.tabs.TabLayoutMediator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class TeaLessonActivity : BaseActivity() {

    private lateinit var binding:ActivityTeaLessonBinding
    private var isFullScreen = false

    private val handler = Handler(Looper.getMainLooper())


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityTeaLessonBinding.inflate(layoutInflater)
        setContentView(binding.root)
        startUpdatingTime()

        binding.viewPager2.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int = 4

            override fun createFragment(position: Int): Fragment {
                return when (position) {
                    0 -> FirstFragment(object : FirstFragment.ClinkEvent{
                        override fun clinkModule(classInfo: ClassInfo) {
                            println("1111213")
                            binding.viewPager2.setCurrentItem(1,false);
                            runOnUiThread{
                                binding.teacherTitle.text=classInfo.className+"正在上课"

                                val cid=classInfo.classId
                                binding.cid.text="cid: $cid"
                                //储存班级id
                                val sharedPreferences = getSharedPreferences("TeacherPrefs", Context.MODE_PRIVATE)
                                val editor = sharedPreferences.edit()
                                editor.putInt("ClassId", cid)
                                editor.apply()
                            }
                        }

                    })
                    1 -> InteractiveFragment()
                    2 -> LiveFragment()
                    else -> LuboFragment() // 你可以在这里替换为其他 Fragment
                }
            }
        }

        // 绑定 TabLayout 和 ViewPager2
        TabLayoutMediator(binding.tabLayout, binding.viewPager2) { tab, position ->
            tab.text = when (position) {
                0 -> "我的课堂"
                1 -> "课堂互动"
                2 -> "视频直播"
                3 -> "录播"
                else -> null
            }
        }.attach()

        init()
    }



    private fun startUpdatingTime() {
        handler.post(object : Runnable {
            override fun run() {
                // 格式化当前时间
                val currentTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

                // 将当前时间设置为TextView的文本
                binding.lessonTime.text = currentTime

                // 每秒更新一次
                handler.postDelayed(this, 1000)
            }
        })
    }


    private fun init(){

    }



    override fun onDestroy() {
        super.onDestroy()
    }
}