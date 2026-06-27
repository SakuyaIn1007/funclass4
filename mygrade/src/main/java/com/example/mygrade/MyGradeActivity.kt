package com.example.mygrade


import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mygrade.databinding.ActivityMyGradeBinding

class MyGradeActivity : BaseActivity() {

    private lateinit var binding: ActivityMyGradeBinding
    private lateinit var gradeAdapter: GradeAdapter
    private lateinit var wordGroupView: WordGroupView
    private lateinit var rankingBoardAdapter: RankingBoardAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyGradeBinding.inflate(layoutInflater)
        setContentView(binding.root)


        AndroidChartInit(binding.barchart)




        // 获取传递过来的 realName 值
        val realName = intent.getStringExtra("realName")
        if (realName != null) {
            binding.tvHi.setText("你好,$realName")
            binding.tvTop1Name.setText(realName)
        }



        wordGroupView = findViewById(R.id.wordGroupView)

        val words = listOf("勤奋", "认真","专注", "有上进心", "勤学好问")
        wordGroupView.setWords(words)

        gradeTableSetup()

        // 设置排名表
        rankingBoardSetup()


        binding.ivMyGradeBack.setOnClickListener {
            finish()
        }
    }

    private fun gradeTableSetup() {
        val gradeList = listOf(
            GradeInfo("2024年9月10日语文作业", 95),
            GradeInfo("2024年9月11日数学作业", 90),
            GradeInfo("2024年9月12日英语作业", 80),
            GradeInfo("2024年9月13日科学作业", 90),
            GradeInfo("2024年9月14日技术作业", 60),
            GradeInfo("2024年9月15日语文作业", 95),
            GradeInfo("2024年9月16日数学作业", 90),
            GradeInfo("2024年9月17日英语作业", 80),
            GradeInfo("2024年9月18日科学作业", 90),
            GradeInfo("2024年9月19日技术作业", 90),
            GradeInfo("2024年9月20日语文作业", 80),
            GradeInfo("2024年9月21日数学作业", 90)
        )

        binding.rvGradeScore.layoutManager = LinearLayoutManager(this)
        gradeAdapter = GradeAdapter(this, gradeList)
        binding.rvGradeScore.adapter = gradeAdapter
    }


    private fun rankingBoardSetup() {
        val rankingInfoList = listOf(
            RankingInfo("4", R.drawable.stu1, "刘雅婷"),
            RankingInfo("5", R.drawable.stu2, "冯晓红"),
            RankingInfo("6", R.drawable.stu3, "朱天宇"),
            RankingInfo("7", R.drawable.stu4, "陈凯旋"),
            RankingInfo("8", R.drawable.stu5, "杨丽娜"),
            RankingInfo("9", R.drawable.stu6, "周小雪"),
            RankingInfo("10", R.drawable.stu7, "王伟杰"),
            RankingInfo("11", R.drawable.stu8, "魏子轩"),
            RankingInfo("12", R.drawable.stu9, "罗丽丽"),
            RankingInfo("13", R.drawable.stu1, "朱佳敏"),
            RankingInfo("14", R.drawable.stu2, "林浩杰"),
            RankingInfo("15", R.drawable.stu3, "许梦婷"),
            RankingInfo("16", R.drawable.stu4, "刘婉儿"),
            RankingInfo("17", R.drawable.stu5, "赵磊"),
            RankingInfo("18", R.drawable.stu6, "黄晓峰")
        )
        binding.rvRankingBoard.layoutManager = LinearLayoutManager(this)
        rankingBoardAdapter = RankingBoardAdapter(this, rankingInfoList)
        binding.rvRankingBoard.adapter = rankingBoardAdapter
    }
}
