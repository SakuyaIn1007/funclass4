package com.example.teachertestwork.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.teachertestwork.fragments.Student
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jxxy.debug.common.base.BaseViewModel
import org.json.JSONObject
import java.io.IOException

class GradingViewModel : BaseViewModel() {

    private val client = OkHttpClient()

    private val _students = MutableLiveData<List<Student>>()
    val students: LiveData<List<Student>> = _students

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun fetchTestDetails(testId: String?, token: String) {
        _isLoading.value = true
        val url = if (testId == null) {
            "http://47.121.185.247:8888/testWork/acquireDetailsNew?type=1"
        } else {
            "http://47.121.185.247:8888/testWork/acquireDetails?testId=$testId&type=1"
        }

        val request = Request.Builder()
            .url(url)
            .header("satoken", token)
            .build()

        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                _isLoading.postValue(false)
            }

            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                if (response.isSuccessful) {
                    val responseBody = response.body?.string()
                    responseBody?.let {
                        val json = JSONObject(it)
                        val dataArray = json.getJSONArray("data")
                        val studentList = parseJsonToStudentList(dataArray)
                        _students.postValue(studentList)
                    }
                }
                _isLoading.postValue(false)
            }
        })
    }

    private fun parseJsonToStudentList(dataArray: org.json.JSONArray): List<Student> {
        val studentList = mutableListOf<Student>()
        for (i in 0 until dataArray.length()) {
            val item = dataArray.getJSONObject(i)
            val student = Student(
                studentId = item.getInt("studentId"),
                username = item.getString("username"),
                studentAnswer = item.getString("studentAnswer"),
                accomplish = item.getInt("accomplish"),
                grade = item.optString("grade", "")
            )
            studentList.add(student)
        }
        return studentList
    }
}
