package com.example.information.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.information.MyCourse
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jxxy.debug.common.base.BaseViewModel
import org.json.JSONObject
import java.io.IOException

class InformationViewModel : BaseViewModel() {

    private val client = OkHttpClient()

    private val _courses = MutableLiveData<List<MyCourse>>()
    val courses: LiveData<List<MyCourse>> = _courses

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun fetchMyCourse(token: String) {
        _isLoading.value = true
        val url = HttpUrl.Builder()
            .scheme("http")
            .host("47.121.185.247")
            .port(8888)
            .addPathSegment("userclass")
            .addPathSegment("getMyTimetable")
            .build()

        val request = Request.Builder()
            .header("satoken", token)
            .url(url)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                _isLoading.postValue(false)
                _error.postValue(e.message)
            }

            override fun onResponse(call: Call, response: okhttp3.Response) {
                response.use {
                    if (!response.isSuccessful) {
                        _isLoading.postValue(false)
                        _error.postValue("Request failed: $response")
                        return
                    }
                    val responseData = response.body?.string()
                    if (responseData != null) {
                        val jsonObject = JSONObject(responseData)
                        val data = jsonObject.getJSONArray("data")
                        val courses = mutableListOf<MyCourse>()
                        for (i in 0 until data.length()) {
                            val courseJson = data.getJSONObject(i)
                            val subject = courseJson.getString("subject")
                            val teacherId = courseJson.getString("teacherId")
                            courses.add(MyCourse(subject, teacherId))
                        }
                        _courses.postValue(courses)
                        _isLoading.postValue(false)
                    }
                }
            }
        })
    }
}
