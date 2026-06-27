package com.example.teachertestwork.fragments

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Spinner
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.teachertestwork.BankDetailsActivity
import com.example.teachertestwork.R
import com.example.teachertestwork.adapters.BankListAdapter
import com.example.teachertestwork.adapters.ItemFolderAdapter
import com.example.teachertestwork.databinding.FragmentBankdetailsBinding

import com.example.teachertestwork.pojo.BankInfo
import com.example.teachertestwork.pojo.QuestionInfo
import com.example.teachertestwork.pojo.QuestionInfoo
import com.example.teachertestwork.pojo.Test
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class BankDetailsFragment : Fragment() {
    private var _binding: FragmentBankdetailsBinding?=null
    private val binding get() = _binding!!
    private val tests = mutableListOf<Test>()
    private var publishTeacherId:Int=0
    private lateinit var adapter: BankListAdapter
    private lateinit var questionInfoList: MutableList<QuestionInfoo>
    private var delete_flag = false
    private var isSelected=false
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentBankdetailsBinding.inflate(inflater, container, false)
        questionInfoListInit()
        init()
        val sharedPreferences = requireContext().getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
        publishTeacherId= sharedPreferences.getInt("userId", 0)
        adapter = BankListAdapter(questionInfoList)
        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.selectAll.setOnClickListener {
            // 切换全选/取消全选
            val isCurrentlySelected = isSelected
            binding.selectAll.setBackgroundResource(
                if (!isCurrentlySelected) R.drawable.bank_selected else R.drawable.bank_select
            )
            isSelected=!isSelected
            questionInfoList.forEach {questionInfoo ->
                questionInfoo.isSelected=isSelected
            }
            adapter.updateList(questionInfoList)
            binding.tvAll.text = if (isCurrentlySelected) "全选" else "取消全选"

        }

        binding.send.setOnClickListener {
            // 处理发送逻辑
            // 例如，获取已选中的项
            val selectedItems = questionInfoList.filter { it.isSelected }
            showAddTestDialog()
        }
        return binding.root
}

private fun init() {

    }
    private fun questionInfoListInit() {
        questionInfoList = mutableListOf(
            QuestionInfoo("如图，平行四边形 ABCD的对角线交于点0，且 AB=5，AOCD 的周长为 23,则平行四边形BCD的两条对角线的和是",
                R.drawable.question_img1,
                mutableListOf("18","28","36","46"),
                "36",1),
            QuestionInfoo("如图，将矩形ABCD沿直线E折叠(点E在DC边上)，折叠后顶点D恰好落在边BC上的点F处，若AD=10，AB=8，则CE的长为",
                R.drawable.question_img2,
                mutableListOf("5","4","3","2"),
                "3",1),
            QuestionInfoo("小李和小陆从A地出发，骑自行车沿同一条路行驶到B地，他们离出发地的距离 s(单位:km)和行驶时间:(单位:h)之间的函数关系的图象如图所示，根据图中信息，有下列说法:\n" +
                    "(1)他们都行驶了 20 km;\n" +
                    "(2)小陆全程共用了 1.5h;*\n" +
                    "(3)小李和小陆相遇后，小李的速度小于小陆的速度;\n" +
                    "(4)小李在途中停留了 0.5h.\n" +
                    "其中正确的有",
                R.drawable.question_img3,
                mutableListOf("4个","3个","2个","1个"),
                "4个",1),
            QuestionInfoo("某小组5名同学在一周内参加家务劳动的时间如下表所示，关于“劳动时间的这组数据，下列说法正确的是",
                R.drawable.question_img4,
                mutableListOf("中位数是 4，平均数是 3.75","众数是 4，平均数是 3.75","中位数是 4，平均数是 3.8","众数是 2，平均数是 3.8"),
                "C",1),
            QuestionInfoo("下表记录了甲、乙、丙、丁四名跳远运动员选拔赛成绩的平均数x与方差。根据表中数据，要从中选择一名成绩好又发挥稳定的运动员参加比赛，应该选择：",
                R.drawable.question_img5,
                mutableListOf("甲","乙","丙","丁"),
                "甲",1),
        )
    }
    private fun showAddTestDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_test, null)
        val etTestTitle = dialogView.findViewById<EditText>(R.id.et_testTitle)
        val rgTestType = dialogView.findViewById<RadioGroup>(R.id.rg_testType)
        val etQuestionIds = dialogView.findViewById<EditText>(R.id.et_questionIds)
        val spinnerJoinClasses: Spinner = dialogView.findViewById(R.id.spinner_joinClasses)
        val etStartTime = dialogView.findViewById<EditText>(R.id.et_startTime)
        val etEndTime = dialogView.findViewById<EditText>(R.id.et_endTime)

        // 初始化Spinner数据源
        val classList = listOf("七年级(1)班", "七年级(2)班", "七年级(3)班")
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, classList)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerJoinClasses.adapter = spinnerAdapter

        etStartTime.setOnClickListener {
            showDateTimePickerDialog(etStartTime)
        }

        etEndTime.setOnClickListener {
            showDateTimePickerDialog(etEndTime)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("添加考试/作业")
            .setView(dialogView)
            .setPositiveButton("完成") { dialog, _ ->
                val testTitle = etTestTitle.text.toString()
                val testType = when (rgTestType.checkedRadioButtonId) {
                    R.id.rb_homework -> 1
                    R.id.rb_exam -> 2
                    else -> 0
                }
                val questionIds = etQuestionIds.text.toString()

                val selectedClass = spinnerJoinClasses.selectedItem.toString()
                val joinClasses = when (selectedClass) {
                    "七年级(1)班" -> 1
                    "七年级(2)班" -> 2
                    "七年级(3)班" -> 3
                    else -> 0
                }.toString()

                val startTime = etStartTime.text.toString()
                val endTime = etEndTime.text.toString()

                val newTest = Test(testTitle, testType, questionIds, joinClasses, startTime, endTime)
                tests.add(newTest)
                adapter.notifyItemInserted(tests.size - 1)

                // 发送POST请求
                postTestWork(newTest)

                dialog.dismiss()
            }
            .setNegativeButton("取消") { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }



    private fun postTestWork(test: Test) {
        val url = "http://47.121.185.247:8888/testWork/createTestWork"
        val client = OkHttpClient()

        val json = JSONObject()
        json.put("testTitle", test.testTitle)
        json.put("testType", test.testType)
        json.put("questionIds", "["+test.questionIds+"]")
        json.put("joinClasses", "["+test.joinClasses+"]")
        json.put("startTime", test.startTime)
        json.put("endTime", test.endTime)
        json.put("publishTeacherId", publishTeacherId)

        val requestBody = RequestBody.create("application/json; charset=utf-8".toMediaType(), json.toString())

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                e.printStackTrace()
                // 请求失败处理
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    // 请求成功处理
                    Log.d("12ee", "onResponse: cg")
                } else {
                    // 请求失败处理
                    Log.d("12ee", "onResponse: sb")
                }
            }
        })
    }

    private fun showDateTimePickerDialog(editText: EditText) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        DatePickerDialog(requireContext(), { _, selectedYear, selectedMonth, selectedDay ->
            TimePickerDialog(requireContext(), { _, selectedHour, selectedMinute ->
                calendar.set(selectedYear, selectedMonth, selectedDay, selectedHour, selectedMinute)
                val formattedDateTime = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", Locale.getDefault()).format(calendar.time)
                editText.setText(formattedDateTime)
            }, hour, minute, true).show()
        }, year, month, day).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}