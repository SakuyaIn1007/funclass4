package com.example.teachertestwork.fragments

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Spinner
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.teachertestwork.R
import com.example.teachertestwork.adapters.TestAdapter
import com.example.teachertestwork.databinding.FragmentCreateBinding
import com.example.teachertestwork.pojo.Test
import com.example.teachertestwork.viewmodel.CreateTestWorkViewModel
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


class CreateFragment : Fragment() {
    private var _binding: FragmentCreateBinding? = null
    private val binding get() = _binding!!

    private val tests = mutableListOf<Test>()
    private val adapter = TestAdapter(tests)
    private lateinit var viewModel: CreateTestWorkViewModel
    private var publishTeacherId:Int=0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentCreateBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[CreateTestWorkViewModel::class.java]

        binding.rvPostTest.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPostTest.adapter = adapter

        binding.ivAddNewTest.setOnClickListener {
            showAddTestDialog()
        }

        val sharedPreferences = requireContext().getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
        publishTeacherId = sharedPreferences.getInt("userId", 0)

    }

    private fun showAddTestDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_test, null)
        val etTestTitle = dialogView.findViewById<EditText>(R.id.et_testTitle)
        val rgTestType = dialogView.findViewById<RadioGroup>(R.id.rg_testType)
        val etQuestionIds = dialogView.findViewById<EditText>(R.id.et_questionIds)
        val spinnerJoinClasses: Spinner = dialogView.findViewById(R.id.spinner_joinClasses)
        val etStartTime = dialogView.findViewById<EditText>(R.id.et_startTime)
        val etEndTime = dialogView.findViewById<EditText>(R.id.et_endTime)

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
        val json = JSONObject()
        json.put("testTitle", test.testTitle)
        json.put("testType", test.testType)
        json.put("questionIds", "["+test.questionIds+"]")
        json.put("joinClasses", "["+test.joinClasses+"]")
        json.put("startTime", test.startTime)
        json.put("endTime", test.endTime)
        json.put("publishTeacherId", publishTeacherId)

        viewModel.postTestWork(json)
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
