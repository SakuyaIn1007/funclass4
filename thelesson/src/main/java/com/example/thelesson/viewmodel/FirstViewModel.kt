package com.example.thelesson.viewmodel

import ClassInfo
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.thelesson.Schedule
import com.example.thelesson.TimeTableResponse
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jxxy.debug.common.base.BaseViewModel
import org.jxxy.debug.common.data.PreferencesManager
import java.io.IOException
import java.time.DayOfWeek
import java.time.LocalDate

class FirstViewModel(private val prefs: PreferencesManager) : BaseViewModel() {

    private val host = "47.121.185.247"

    private val _teacherClassList = MutableLiveData<List<ClassInfo>>()
    val teacherClassList: LiveData<List<ClassInfo>> = _teacherClassList

    private val scheduleList = ArrayList<Schedule>()

    fun loadTimeTable() {
        launchOnIO {
            val client = OkHttpClient()
            val url = HttpUrl.Builder()
                .scheme("http")
                .host(host)
                .port(8888)
                .addEncodedPathSegment("userclass")
                .addEncodedPathSegment("getMyTimetable")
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
                    val timeTableResponse = gson.fromJson(resBody, TimeTableResponse::class.java)
                    if (timeTableResponse.code == 200) {
                        val today = LocalDate.now()
                        val dayOfWeekNumber = today.dayOfWeek.value

                        val classes = timeTableResponse.data
                        val classList = ArrayList<ClassInfo>()
                        scheduleList.clear()

                        for (css in classes) {
                            val type = object : TypeToken<List<Int>>() {}.type
                            val list: List<Int> = gson.fromJson(css.classWeek, type)
                            val newList = listOf(*list.toTypedArray())

                            scheduleList.add(
                                Schedule(
                                    css.className ?: "",
                                    css.classPlace ?: "",
                                    css.teacherId?.toString() ?: "",
                                    newList,
                                    css.startLesson,
                                    css.span,
                                    css.weekday,
                                    1
                                )
                            )

                            if (css.weekday == dayOfWeekNumber) {
                                classList.add(ClassInfo(css.className ?: "", "1", css.classId))
                            }
                        }

                        _teacherClassList.postValue(classList)
                    }
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }
}
