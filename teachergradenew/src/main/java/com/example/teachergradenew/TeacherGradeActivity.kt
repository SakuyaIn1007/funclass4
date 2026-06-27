package com.example.teachergradenew

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.teachergradenew.databinding.ActivityTeacherGradeBinding

class TeacherGradeActivity : BaseActivity() {
    private lateinit var binding: ActivityTeacherGradeBinding
    private lateinit var spinnerHomeworkGrade: Spinner
    private lateinit var recyclerViewHomeworkGrade: RecyclerView
    private lateinit var homeworkGradeAdapter: HomeworkGradeAdapter
    private var analyseList = ArrayList<AnalyseData>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=ActivityTeacherGradeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val teacherName=intent.getStringExtra("realName")
        binding.tvTeacherName.text="Hi,$teacherName 老师"

        AndroidChartInit(binding.barchart)

        spinnerHomeworkGrade = findViewById(R.id.Spinner_HomeworkGrade)
        recyclerViewHomeworkGrade = findViewById(R.id.rv_HomeworkGrade)

        val homeworkList = listOf("作业1", "作业2", "作业3")
        val spinnerAdapter = ArrayAdapter(this, R.layout.spinner_item, homeworkList)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerHomeworkGrade.adapter = spinnerAdapter

        recyclerViewHomeworkGrade.layoutManager = LinearLayoutManager(this)

        // 监听 Spinner 的选择事件
        spinnerHomeworkGrade.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedHomework = homeworkList[position]
                val homeworkGrades = getHomeworkGrades(selectedHomework)
                homeworkGradeAdapter = HomeworkGradeAdapter(homeworkGrades)
                recyclerViewHomeworkGrade.adapter = homeworkGradeAdapter
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // 当没有选择时的处理逻辑
            }
        }


        analyseList.clear()
        analyseList.add(AnalyseData("第1小题",18,24))
        analyseList.add(AnalyseData("第2小题",17,24))
        analyseList.add(AnalyseData("第3小题",20,24))
        analyseList.add(AnalyseData("第4小题",10,24))
        analyseList.add(AnalyseData("第5小题",21,24))
        analyseList.add(AnalyseData("第6小题",14,24))
        analyseList.add(AnalyseData("第7小题",4,24))
        analyseList.add(AnalyseData("第8小题",6,24))
        analyseList.add(AnalyseData("第9小题",23,24))
        binding.analyseAdapter.adapter=AnalyseAdapter(analyseList)
        binding.analyseAdapter.layoutManager=LinearLayoutManager(binding.root.context)

        binding.ivTeacherGradeBack.setOnClickListener { finish() }

        spinnersInit()
    }

    private fun spinnersInit(){
        val options = arrayOf("七年级一班语文", "七年级二班语文", "七年级三班语文", "七年级四班语文")
        val adapter = ArrayAdapter(this, R.layout.spinner_item, options)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.Spinner1.adapter = adapter
        binding.SpinnerTop.adapter = adapter


        val options2 = arrayOf("七年级一班月考1", "七年级一班月考2", "七年级二班月考1", "七年级二班月考2")
        val adapter2 = ArrayAdapter(this, R.layout.spinner_item, options2)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.Spinner2.adapter = adapter2


    }

    private fun getHomeworkGrades(homework: String): List<HomeworkGrade> {
        return when (homework) {
            "作业1" -> listOf(
                HomeworkGrade("潘雪莉", R.drawable.grade_a),
                HomeworkGrade("何文博", R.drawable.grade_a),
                HomeworkGrade("朱佳敏", R.drawable.grade_b),
                HomeworkGrade("魏子轩", R.drawable.grade_b),
                HomeworkGrade("宋佳琪", R.drawable.grade_b),
                HomeworkGrade("朱天宇", R.drawable.grade_b),
                HomeworkGrade("刘雅婷", R.drawable.grade_b),
                HomeworkGrade("林浩杰", R.drawable.grade_c),
                HomeworkGrade("罗丽丽", R.drawable.grade_c),
                HomeworkGrade("陈凯旋", R.drawable.grade_c),
                HomeworkGrade("邬子轩", R.drawable.grade_c),
                HomeworkGrade("李佳敏", R.drawable.grade_c),
                HomeworkGrade("孙志鹏", R.drawable.grade_c),
                HomeworkGrade("李明华", R.drawable.grade_c)
            )
            "作业2" -> listOf(
                HomeworkGrade("邬子轩", R.drawable.grade_a),
                HomeworkGrade("陈凯旋", R.drawable.grade_a),
                HomeworkGrade("潘雪莉", R.drawable.grade_a),
                HomeworkGrade("朱佳敏", R.drawable.grade_b),
                HomeworkGrade("何文博", R.drawable.grade_b),
                HomeworkGrade("宋佳琪", R.drawable.grade_b),
                HomeworkGrade("刘雅婷", R.drawable.grade_b),
                HomeworkGrade("罗丽丽", R.drawable.grade_c),
                HomeworkGrade("魏子轩", R.drawable.grade_c),
                HomeworkGrade("李明华", R.drawable.grade_c),
                HomeworkGrade("李佳敏", R.drawable.grade_c),
                HomeworkGrade("林浩杰", R.drawable.grade_c),
                HomeworkGrade("朱天宇", R.drawable.grade_c),
                HomeworkGrade("孙志鹏", R.drawable.grade_c)
            )
            "作业3" -> listOf(
                HomeworkGrade("邬子轩", R.drawable.grade_a),
                HomeworkGrade("陈凯旋", R.drawable.grade_b),
                HomeworkGrade("潘雪莉", R.drawable.grade_b),
                HomeworkGrade("朱佳敏", R.drawable.grade_b),
                HomeworkGrade("何文博", R.drawable.grade_c),
                HomeworkGrade("宋佳琪", R.drawable.grade_c),
                HomeworkGrade("刘雅婷", R.drawable.grade_c),
                HomeworkGrade("罗丽丽", R.drawable.grade_c),
                HomeworkGrade("魏子轩", R.drawable.grade_c),
                HomeworkGrade("李明华", R.drawable.grade_c),
                HomeworkGrade("李佳敏", R.drawable.grade_c),
                HomeworkGrade("林浩杰", R.drawable.grade_c),
                HomeworkGrade("朱天宇", R.drawable.grade_c),
                HomeworkGrade("孙志鹏", R.drawable.grade_c)
            )
            else -> emptyList()
        }
    }





}