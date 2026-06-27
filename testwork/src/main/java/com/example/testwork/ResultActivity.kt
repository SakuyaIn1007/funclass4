package com.example.testwork

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.testwork.databinding.ActivityResultBinding
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.graphics.Color
import android.preference.PreferenceManager
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.testwork.adapters.AnswerCardAdapter
import com.example.testwork.adapters.ResultCardAdapter
import com.example.testwork.pojo.ResultQuestionInfo

class ResultActivity : BaseActivity() {

    private lateinit var binding: ActivityResultBinding
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences("user_id_list", Context.MODE_PRIVATE)
        val correctAnswersCount = intent.getIntExtra("correctAnswersCount", 0)
        val totalQuestionsCount = intent.getIntExtra("totalQuestionsCount", 0)


        val resultQuestionInfos = resultInfoListInit()
        binding.testRecyclerView.adapter = ResultCardAdapter(resultQuestionInfos)
        binding.testRecyclerView.layoutManager = LinearLayoutManager(binding.root.context)


        Log.d("3d2", "onCreate: " + intent.getLongExtra("timeTaken", 0L))
        Log.d("wdsc", "onCreate: $correctAnswersCount    $totalQuestionsCount")

        val scorePercentage = (correctAnswersCount.toFloat() / totalQuestionsCount) * 100
        binding.tvCorrectNumber.text = "$correctAnswersCount"
        binding.tvTotalNumber.text = "/$totalQuestionsCount"
        binding.progressBar.progress = scorePercentage.toInt()

        when {
            scorePercentage >= 85 -> {
                binding.ivHomeworkGrade.setImageResource(R.drawable.grade_a)
                binding.tvCorrectNumber.setTextColor(Color.parseColor("#36ff44"))
                binding.progressBar.progressTintList = ColorStateList.valueOf(Color.parseColor("#36ff44"))
            }
            scorePercentage >= 60 -> {
                binding.ivHomeworkGrade.setImageResource(R.drawable.grade_b)
                binding.tvCorrectNumber.setTextColor(Color.parseColor("#27a1e0"))
                binding.progressBar.progressTintList = ColorStateList.valueOf(Color.parseColor("#27a1e0"))
            }
            else -> {
                binding.ivHomeworkGrade.setImageResource(R.drawable.grade_c)
                binding.tvCorrectNumber.setTextColor(Color.parseColor("#e73a22"))
                binding.progressBar.progressTintList = ColorStateList.valueOf(Color.parseColor("#e73a22"))
            }
        }

        val testId = intent.getIntExtra("testId", -1)
        Log.d("4r3r34", "onCreate: $testId")
        if (testId != -1) {

            val testIdList = getTestIdList()
            if (testId !in testIdList) {
                testIdList.add(testId)
                saveTestIdList(testIdList)
            }
            Log.d("4r3r34", "jin: $testIdList")
        }

        binding.ivHomeworkResultBack.setOnClickListener {
            finish() // 结束当前 Activity 并返回到第一个 Activity
        }
    }

    private fun resultInfoListInit():MutableList<ResultQuestionInfo>{
        return mutableListOf(
            ResultQuestionInfo("小李和小陆从A地出发，骑自行车沿同一条路行驶到B地，他们离出发\n" +
                    "地的距离 s(单位:km)和行驶时间:(单位:h)之间的函数关系的图象如图月\n" +
                    "示，根据图中信息，有下列说法:\n" +
                    "(1)他们都行驶了 20 km;\n" +
                    "(2)小陆全程共用了 1.5h;*\n" +
                    "(3)小李和小陆相遇后，小李的速度小于小陆的速度\n" +
                    "(4)小李在途中停留了 0.5h.\n" +
                    "其中正确的有",
                R.drawable.question_img3,
                1, mutableListOf("4个","3个","2个","1个"), null,null,"A"),
            ResultQuestionInfo("某小组5名同学在一周内参加家务劳动的时间如下表所示，关于“劳动\n" +
                    "时间的这组数据，下列说法正确的是",
                R.drawable.question_img4,
                1, mutableListOf("中位数是 4，平均数是 3.75","众数是 4，平均数是 3.75","中位数是 4，平均数是 3.8","众数是 2，平均数是 3.8"),
                null,null,"C"
            ),
            ResultQuestionInfo("下表记录了甲、乙、丙、丁四名跳远运动员选拔赛成绩的平均数x与方差。根据表中数据，要从中选择一名成绩好又发挥稳定的运动员参加\n" +
                    "比赛，应该选择:",
                R.drawable.question_img5,
                1, mutableListOf("甲","乙","丙","丁"),null,null,"A"
            ),
            ResultQuestionInfo("已知a+b=4，ab=-12，求a^2+b^2的值?",
                null,2,null,null,null,"40"),
            ResultQuestionInfo("在直角坐标系中，点A(2，3)关于x轴的对称点坐标为___。",
                null,2,null,null,null,"(2,-3)"),
        )
    }

    private fun getTestIdList(): MutableList<Int> {
        val testIdString = sharedPreferences.getString("testIdList", "") ?: ""
        return if (testIdString.isNotEmpty()) {
            Log.d("4r3r34", "onCreate: $testIdString")
            testIdString.split(",").map { it.toInt() }.toMutableList()
        } else {
            Log.d("4r3r34", "onCreate: 2")
            mutableListOf()
        }
    }

    private fun saveTestIdList(testIdList: List<Int>) {
        val testIdString = testIdList.joinToString(",")
        sharedPreferences.edit().putString("testIdList", testIdString).apply()
    }
}
