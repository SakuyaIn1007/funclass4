package com.example.testwork

import com.example.testwork.fragments.HomeworkFragment
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.testwork.adapters.ClassificationAdapter
import com.example.testwork.databinding.ActivityTestworkBinding
import com.example.testwork.fragments.ExamFragment
import com.example.testwork.fragments.MistakeFragment
import com.example.testwork.pojo.HomeworkItem


class TestworkActivity : BaseActivity(), ClassificationAdapter.OnItemClickListener {

    private lateinit var binding: ActivityTestworkBinding
    private var userId = 0
    private val testIdList = mutableListOf<Int>()
    private lateinit var adapter: ClassificationAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTestworkBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userId = intent.getIntExtra("userId", 0)
        val sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE)
        sharedPreferences.edit().putInt("userId", userId).apply()

        // 从 SharedPreferences 获取 testId 列表
        val testIdString =
            getSharedPreferences("user_id_list", MODE_PRIVATE).getString("testIdList", "")
        if (testIdString != null && testIdString.isNotEmpty()) {
            testIdList.addAll(testIdString.split(",").map { it.toInt() })
        }

        Log.d("4r3r34", "testactivity: $testIdList")

        binding.ivTestworkback.setOnClickListener {
            finish()
        }


        val items = listOf(
            HomeworkItem(R.drawable.work_set, "我的作业"),
            HomeworkItem(R.drawable.grade_set, "我的考试"),
//            HomeworkItem(R.drawable.error_set, "错题集")
        )

        adapter = ClassificationAdapter(items, this)
        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = LinearLayoutManager(this)

        //？？？？
        //start里的内容
    }

    override fun onStart() {
        super.onStart()
        adapter.setPosition(0)
        if (intent.getBooleanExtra("navigateToHomework", false)) {
            val fragment = HomeworkFragment()
            fragment.arguments = Bundle().apply {
                putInt("correctAnswersCount", intent.getIntExtra("correctAnswersCount", 0))
                putInt("totalQuestionsCount", intent.getIntExtra("totalQuestionsCount", 0))
                putLong("timeTaken", intent.getLongExtra("timeTaken", 0L))
                putIntegerArrayList("testIdList", ArrayList(testIdList))
                putBooleanArray("isCorrectArray", intent.getBooleanArrayExtra("isCorrectArray"))
            }
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit()
        } else
//            if (savedInstanceState == null)
        {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, HomeworkFragment())
                .commit()
        }
    }

    override fun onItemClick(item: HomeworkItem) {  // 修改这里，参数类型改为 HomeworkItem
        val fragment = when (item.name) {  // 使用 item.name 获取名称
            "我的作业" -> HomeworkFragment()
            "我的考试" -> ExamFragment()
//            "错题集" -> MistakeFragment()
            else -> null
        }
        fragment?.let {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, it)
                .commit()
        }
    }
    fun acceptIntent(mintent: Intent){
        //保存没问题
        intent.putExtra("navigateToHomework", mintent.getBooleanExtra("navigateToHomework",false))
        intent.putExtra("testId",mintent.getIntExtra("testId",0))
        intent.putExtra("correctAnswersCount", mintent.getIntExtra("correctAnswersCount",0))
        intent.putExtra("totalQuestionsCount", mintent.getIntExtra("totalQuestionsCount",0))
        intent.putExtra("timeTaken", mintent.getLongExtra("timeTaken",0))
        intent.putExtra("isCorrectArray", mintent.getBooleanArrayExtra("isCorrectArray"))
    }

}
