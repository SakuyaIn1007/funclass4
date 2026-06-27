package com.example.information

import android.os.Bundle
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.information.databinding.ActivityInformationBinding
import com.example.information.viewmodel.InformationViewModel

class InformationActivity : BaseActivity() {

    private lateinit var binding: ActivityInformationBinding
    private lateinit var viewModel: InformationViewModel
    private var username: String? = null
    private var realName: String? = null
    private var userId: Int = 0
    private var userRole: String? = null
    private var phone: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityInformationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        username = intent.getStringExtra("username")
        realName = intent.getStringExtra("realName")
        userId = intent.getIntExtra("userId", 0)
        userRole = intent.getStringExtra("userRole")
        phone = intent.getStringExtra("phone")

        initInformation()
        setupViewModel()
        fetchMyCourse()

        binding.ivInformationBack.setOnClickListener { finish() }
    }

    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[InformationViewModel::class.java]
        viewModel.courses.observe(this) { courses ->
            binding.rvMyCourse.layoutManager = LinearLayoutManager(this)
            binding.rvMyCourse.adapter = MyAdapter(courses)
        }
    }

    private fun initInformation() {
        binding.tvUserNmae.text = username
        binding.tvUserRole.text =
            if (userRole == "1") "学生" else if (userRole == "2") "老师" else "未知"
        binding.tvMyCourse.text =
            if (userRole == "1") "我选的课程" else if (userRole == "2") "我教的课程" else "未知"
        binding.tvUserId.text = userId.toString()
        binding.tvRealName.text = realName
        binding.tvPhoneNumber.text = phone
    }

    private fun fetchMyCourse() {
        val sharedPreferences = getSharedPreferences("login_prefs", MODE_PRIVATE)
        val token = sharedPreferences.getString("token", null) ?: ""
        viewModel.fetchMyCourse(token)
    }

}
