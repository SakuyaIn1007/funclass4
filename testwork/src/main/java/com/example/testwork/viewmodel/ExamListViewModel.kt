package com.example.testwork.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.testwork.pojo.Exam
import com.google.gson.Gson
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jxxy.debug.common.base.BaseViewModel
import org.jxxy.debug.common.data.PreferencesManager
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class ExamListViewModel(private val prefs: PreferencesManager) : BaseViewModel() {

    private val _exams = MutableLiveData<List<Exam>>()
    val exams: LiveData<List<Exam>> = _exams

    fun loadExams() {
        launchOnIO {
            val client = OkHttpClient()
            val url = HttpUrl.Builder()
                .scheme("http")
                .host("47.121.185.247")
                .port(8888)
                .addEncodedPathSegment("testWork")
                .addEncodedPathSegment("getMyTestWork")
                .build()

            val token = prefs.token

            val request = Request.Builder()
                .header("satoken", "$token")
                .url(url)
                .build()

            try {
                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val resBody = response.body?.string()
                    val gson = Gson()
                    val responseObj = gson.fromJson(resBody, Map::class.java)
                    if (responseObj["code"] == 200.0) {
                        val items = responseObj["data"] as List<Map<String, Any>>
                        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", Locale.getDefault())
                        val outputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

                        val examList = mutableListOf<Exam>()
                        for (item in items) {
                            val startTimeStr = item["startTime"] as String
                            val endTimeStr = item["endTime"] as String

                            val startTime: Date = inputFormat.parse(startTimeStr)
                            val endTime: Date = inputFormat.parse(endTimeStr)

                            val formattedStartTime: String = outputFormat.format(startTime)
                            val formattedEndTime: String = outputFormat.format(endTime)

                            examList.add(
                                Exam(
                                    (item["testId"] as? Double)?.roundToInt() ?: 0,
                                    item["testTitle"] as? String ?: "",
                                    (item["testType"] as? Double)?.roundToInt() ?: 0,
                                    formattedStartTime,
                                    formattedEndTime
                                )
                            )
                        }
                        _exams.postValue(examList)
                    }
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }
}
