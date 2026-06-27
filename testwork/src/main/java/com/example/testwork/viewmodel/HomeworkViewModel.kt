package com.example.testwork.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.testwork.pojo.TestWork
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

class HomeworkViewModel(private val prefs: PreferencesManager) : BaseViewModel() {

    private val _testWorks = MutableLiveData<List<TestWork>>()
    val testWorks: LiveData<List<TestWork>> = _testWorks

    fun loadHomework() {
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

                        val workList = mutableListOf<TestWork>()
                        for (item in items) {
                            val startTimeStr = item["startTime"] as String
                            val endTimeStr = item["endTime"] as String

                            val startTime: Date = inputFormat.parse(startTimeStr)
                            val endTime: Date = inputFormat.parse(endTimeStr)

                            val formattedStartTime: String = outputFormat.format(startTime)
                            val formattedEndTime: String = outputFormat.format(endTime)

                            workList.add(
                                TestWork(
                                    (item["testId"] as? Double)?.roundToInt() ?: 0,
                                    item["testTitle"] as? String ?: "",
                                    (item["testType"] as? Double)?.roundToInt() ?: 0,
                                    formattedStartTime,
                                    formattedEndTime
                                )
                            )
                        }
                        _testWorks.postValue(workList)
                    }
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }
}
