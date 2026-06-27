package com.example.classroom.activity

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import com.example.classroom.R
import com.example.classroom.adapter.ImagePagerAdapter
import com.example.classroom.databinding.ActivityClassResultBinding

class ClassResultActivity : BaseActivity() {

    private var isCheckIn :Boolean=false
    private var QuizCount=0
    private var QuizRightCount=0
    private var ActivityLevel=0
    private var className:String?=null
    private var realName: String? = null
    private lateinit var viewPager: ViewPager2
    private lateinit var adapter: ImagePagerAdapter


    private lateinit var binding: ActivityClassResultBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=ActivityClassResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        className=intent.getStringExtra("classname")
        realName=intent.getStringExtra("realname")
        isCheckIn=intent.getBooleanExtra("ischeckin",false)
        QuizCount=intent.getIntExtra("quizcount",0)
        QuizRightCount=intent.getIntExtra("quizroghtcount",0)
        ActivityLevel=intent.getIntExtra("activitylevel",0)

        initStudentName()
        initclassName()
        initCheckInResult()
        initActivityLevel()
        initQuizResult()

        val screenshotList = intent.getStringArrayListExtra("screenshot_list") ?: arrayListOf()

        viewPager = findViewById(R.id.vp_MarkPhoto)
        adapter = ImagePagerAdapter(screenshotList)
        viewPager.adapter = adapter

        binding.ivResultBack.setOnClickListener { finish() }
    }

    private fun initStudentName() {
        realName=intent.getStringExtra("realname")
        binding.tvStudentName.text=realName
    }

    private fun initQuizResult() {
        binding.tvQuizCount.text="/"+QuizCount.toString()
        binding.tvQuizRightNumber.text=QuizRightCount.toString()

        val scorePercentage=(QuizRightCount.toFloat()/QuizCount)*100
        binding.pbQuizResult.progress=scorePercentage.toInt()

        if (isCheckIn){
            binding.tvClassPoint.text=scorePercentage.toInt().toString()
        }else{
            binding.tvClassPoint.text=(scorePercentage.toInt()-30).toString()
        }
    }

    private fun initclassName() {
        className=intent.getStringExtra("classname")
        binding.tvClassName.text=className
    }

    private fun initActivityLevel() {
        binding.tvClassActivityLevel.text=ActivityLevel.toString()
    }

    private fun initCheckInResult() {
        if (isCheckIn){
            binding.ivCheckInResult.setImageResource(R.drawable.yescheckin)
        }else{
            binding.ivCheckInResult.setImageResource(R.drawable.nocheckin)
        }
    }
}