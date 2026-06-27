package com.example.funclass2.Fragment.MainActivityFragments

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.DatePicker
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.editinformation.EditInformationActivity
import com.example.funclass2.R
import com.example.funclass2.RecycleViewAdapter.ClassMateAdapter
import com.example.funclass2.RecycleViewAdapter.CourseAdapter
import com.example.funclass2.databinding.FragmentFourBinding
import com.example.funclass2.pojo.ClassMate
import com.example.funclass2.pojo.Course
import com.example.mygrade.MyGradeActivity
import com.example.mygrade.WordGroupView
import com.hancher.contribution.ContributionConfig
import com.hancher.contribution.ContributionView
import com.hancher.contribution.ContributionItem
import java.util.*

class FragmentFour : Fragment() {
    private lateinit var binding: FragmentFourBinding
    private lateinit var classmateAdapter: ClassMateAdapter
    private lateinit var courseAdapter: CourseAdapter
    private lateinit var wordGroupView: WordGroupView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentFourBinding.inflate(inflater, container, false)

        initInformation()
        initBirthdayPicker()
        initContributionView()
        initCourse()
        initAIEvaluation()

        binding.cvIn1.setOnClickListener{
            val sharedPreferences = requireContext().getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
            val username = sharedPreferences.getString("username", "默认值")
            val realName = sharedPreferences.getString("realName", "默认值")
            val userId = sharedPreferences.getInt("userId", 0)
            val userRole = sharedPreferences.getString("userRole", "默认值")
            val headimg = sharedPreferences.getString("headimg", "默认值")
            val token = sharedPreferences.getString("token", "默认值")
            val phone = sharedPreferences.getString("phone", "默认值")
            val intent = Intent(binding.root.context, EditInformationActivity::class.java)
            intent.putExtra("realName", realName)
            intent.putExtra("userId",userId)
            intent.putExtra("userRole",userRole)
            intent.putExtra("username",username)
            intent.putExtra("phone",phone)
            binding.root.context.startActivity(intent)
        }



        return binding.root
    }

    private fun initAIEvaluation() {
        val words = listOf(
            "勤奋", "认真","专注","品学兼优","善于思考","谦虚谨慎",
            "不骄不躁","勤奋好学","精益求精","艰苦奋斗","埋头苦干", "聪慧","乐于助人")
        binding.AIEvaluation.setWords(words)
    }

    private fun initInformation() {
        val sharedPreferences = requireContext().getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
        val username = sharedPreferences.getString("username", "默认值")
        val realName = sharedPreferences.getString("realName", "默认值")
        val userId = sharedPreferences.getInt("userId", 0)
        val userRole = sharedPreferences.getString("userRole", "默认值")
        val headimg = sharedPreferences.getString("headimg", "默认值")
        val token = sharedPreferences.getString("token", "默认值")
        val phone = sharedPreferences.getString("phone", "默认值")

        if (userRole.equals("1")){
            binding.tvUserRole.text="学生"
        }else{
            binding.tvUserRole.text="老师"
        }

        binding.tvUserId.text=userId.toString()
        binding.tvUserName.text=username
        binding.tvStudentRealNameInfo.text=realName

    }

    private fun initCourse() {
        val courseList= mutableListOf(
            Course( "七年级(1)班语文"),
            Course( "七年级(1)班政治"),
            Course( "七年级(1)班物理"),
            Course( "七年级(1)班技术"),
            Course( "七年级(1)班美术")
        )
        binding.rvMyCourse.layoutManager=LinearLayoutManager(context)
        courseAdapter=CourseAdapter(courseList)
        binding.rvMyCourse.adapter=courseAdapter
    }


    private fun initContributionView() {
        val contributionView =binding.ContributionView

        val data = mutableListOf<ContributionItem>()
        val calendar = Calendar.getInstance()
        calendar.set(2024, 11, 8)
        val startDate = calendar.time
        for (i in 0 until 210) {
            data.add(ContributionItem(calendar.time, i % 5))
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }

        val config = ContributionConfig()
            .setBorderWidth(2)
            .setBorderColor(0xFF9E9E9E.toInt())
            .setItemRound(5)
            .setMonths(arrayOf("1月", "2月", "3月", "4月", "5月", "6月", "7月", "8月", "9月", "10月", "11月", "12月"))
            .setPadding(4)
            .setRank(intArrayOf(0, 2, 5, 8, 10))
            .setRankColor(intArrayOf(0xFFEBEDF0.toInt(), 0xFF9BE9A8.toInt(), 0xFF40C463.toInt(), 0xFF30A14E.toInt(), 0xFF216E39.toInt()))
            .setWeeks(arrayOf("周日", "周一", "周二", "周三", "周四", "周五", "周六"))
            .setStartOfWeek(Calendar.SUNDAY)
            .setTxtColor(0xFF9E9E9E.toInt())

        contributionView.setData(startDate, data, config)

        contributionView.setOnItemClick(object : ContributionView.OnItemClickListener {
            override fun onClick(position: Int, item: ContributionItem) {
            }
        })

    }



    private fun initBirthdayPicker() {
        binding.tvBirthday.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(
                requireContext(),
                { _: DatePicker, selectedYear: Int, selectedMonth: Int, selectedDay: Int ->
                    val dateString = "${selectedYear}年${selectedMonth + 1}月${selectedDay}日"
                    binding.tvBirthday.text = dateString
                },
                year, month, day
            )

            datePickerDialog.show()
        }
    }


}
