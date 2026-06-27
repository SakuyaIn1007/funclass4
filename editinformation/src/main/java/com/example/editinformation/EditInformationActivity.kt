package com.example.editinformation

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.inputmethod.InputMethodManager
import android.widget.DatePicker
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.editinformation.databinding.ActivityEditInformationBinding
import java.util.Calendar
import com.lljjcoder.citypickerview.widget.CityPicker


class EditInformationActivity : BaseActivity() {
    private lateinit var binding:ActivityEditInformationBinding
    private var realName:String? = null
    private  var userRole:String?=null
    private var userId:Int=0
    private var phone:String?=null
    private var userName:String?=null



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=ActivityEditInformationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        realName = intent.getStringExtra("realName")
        userName = intent.getStringExtra("username")
        userRole = intent.getStringExtra("userRole")
        phone = intent.getStringExtra("phone")
        userId = intent.getIntExtra("userId",0)

        binding.ivEditBack.setOnClickListener { finish() }

        binding.etAddress.setOnClickListener {
            hideKeyboard(binding.etAddress)
            selectAddress()
        }



        initInformation()
        initBirthday()

        binding.SureEdit.setOnClickListener { showConfirmationDialog() }


    }

    private fun selectAddress() {
        val cityPicker = CityPicker.Builder(this)
            .textSize(14)
            .title("地址选择")
            .titleBackgroundColor("#FFFFFF")
            .confirTextColor("#696969")
            .cancelTextColor("#696969")
            .province("浙江省")
            .city("嘉兴市")
            .district("南湖区")
            .textColor(Color.parseColor("#000000"))
            .provinceCyclic(true)
            .cityCyclic(false)
            .districtCyclic(false)
            .visibleItemsCount(7)
            .itemPadding(10)
            .onlyShowProvinceAndCity(false)
            .build()

        cityPicker.show()

        // 监听选择结果
        cityPicker.setOnCityItemClickListener { citySelected ->
            val province = citySelected[0]
            val city = citySelected[1]
            val district = citySelected[2]
            binding.etAddress.setText("$province-$city-$district")
        }
    }

    private fun hideKeyboard(editText: EditText) {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        if (imm.isActive) {
            imm.hideSoftInputFromWindow(editText.windowToken, InputMethodManager.HIDE_NOT_ALWAYS)
        }
    }

    private fun initBirthday() {
        binding.etBirthday.setOnClickListener {
            hideKeyboard(binding.etBirthday)
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(
                this,
                { _: DatePicker, selectedYear: Int, selectedMonth: Int, selectedDay: Int ->
                    val dateString = "${selectedYear}年${selectedMonth + 1}月${selectedDay}日"
                    binding.etBirthday.setText(dateString)
                },
                year, month, day
            )
            datePickerDialog.show()
        }
    }

    private fun initInformation() {
        binding.tvUserId.text = userId.toString()
        binding.tvStudentRealNameInfo.text = realName
        binding.tvUserRole.text = when (userRole) {
            "1" -> "学生"
            "2" -> "老师"
            else -> "未知角色"
        }
        binding.etUserName.hint = userName
        binding.etPhone.hint = phone
    }

    private fun showConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("修改信息")
            .setMessage("你确定要修改信息吗？")
            .setPositiveButton("确认修改") { dialog, _ ->
                dialog.dismiss()
                finish()
            }
            .setNegativeButton("取消") { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }
}