package com.example.group.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.group.response.ClassInfo
import com.example.group.response.ClassInfoResponse
import com.example.group.response.GroupInfoData
import com.example.group.response.GroupInfoResponse
import com.example.group.response.StudentGroupInfo
import com.google.gson.Gson
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.jxxy.debug.common.base.BaseViewModel
import org.jxxy.debug.common.data.PreferencesManager
import java.io.IOException

class GroupViewModel(private val prefs: PreferencesManager) : BaseViewModel() {

    private val baseurl = "47.121.185.247"
    private val gson = Gson()
    private val TAG = "---"

    private val _classInfoList = MutableLiveData<List<ClassInfo>>()
    val classInfoList: LiveData<List<ClassInfo>> = _classInfoList

    private val _groupInfoData = MutableLiveData<GroupInfoData>()
    val groupInfoData: LiveData<GroupInfoData> = _groupInfoData

    private val _joinButtonState = MutableLiveData<JoinButtonState>()
    val joinButtonState: LiveData<JoinButtonState> = _joinButtonState

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private var currentClassId: Int? = null

    data class JoinButtonState(
        val text: String,
        val isJoined: Boolean,
        val isTeacher: Boolean
    )

    fun loadClasses(subject: String?) {
        launchOnIO {
            val client = OkHttpClient()
            val builder = HttpUrl.Builder()
                .scheme("http")
                .host(baseurl)
                .port(8888)
                .addEncodedPathSegment("class")
                .addEncodedPathSegment("getclasses")

            subject?.let {
                builder.addQueryParameter("subject", it)
            }
            val url = builder.build()

            val request = Request.Builder()
                .url(url)
                .get()
                .build()

            try {
                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val resBody = response.body?.string()
                    val responseObj = gson.fromJson(resBody, ClassInfoResponse::class.java)
                    val classList = responseObj.data
                    _classInfoList.postValue(classList)

                    if (!classList.isNullOrEmpty()) {
                        val classId = classList[0].classId
                        currentClassId = classId
                        classId?.let { getClassInfo(it) }
                    }
                }
            } catch (e: IOException) {
                _errorMessage.postValue("网络请求失败: ${e.message}")
            }
        }
    }

    fun getClassInfo(classId: Int) {
        currentClassId = classId
        launchOnIO {
            val client = OkHttpClient()
            val userId = prefs.userId
            val url = HttpUrl.Builder()
                .scheme("http")
                .host(baseurl)
                .port(8888)
                .addEncodedPathSegment("userclass")
                .addEncodedPathSegment("getCourseCondition")
                .addQueryParameter("classId", classId.toString())
                .build()

            val request = Request.Builder()
                .url(url)
                .get()
                .build()

            try {
                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val resBody = response.body?.string()
                    val responseObj = gson.fromJson(resBody, GroupInfoResponse::class.java)
                    val groupInfoData = responseObj.data
                    val groupInfo = groupInfoData.groupInfo
                    val studentGroupInfos = groupInfo.studentGroupInfos

                    _groupInfoData.postValue(groupInfoData)

                    val userRole = prefs.userRole
                    var foundMatch = true
                    for (studentGroupInfo in studentGroupInfos) {
                        if (studentGroupInfo.studentId == userId) {
                            foundMatch = false
                            break
                        }
                    }

                    val isTeacher = "1" != userRole
                    if (foundMatch) {
                        if (isTeacher) {
                            _joinButtonState.postValue(JoinButtonState("锁定分组", false, true))
                        } else {
                            _joinButtonState.postValue(JoinButtonState("加入课程", false, false))
                        }
                    } else {
                        if (isTeacher) {
                            _joinButtonState.postValue(JoinButtonState("取消锁定", true, true))
                        } else {
                            _joinButtonState.postValue(JoinButtonState("取消加入", true, false))
                        }
                    }
                }
            } catch (e: IOException) {
                _errorMessage.postValue("网络请求失败: ${e.message}")
            }
        }
    }

    fun joinCourse(str: String) {
        launchOnIO {
            val client = OkHttpClient()
            val url = HttpUrl.Builder()
                .scheme("http")
                .host(baseurl)
                .port(8888)
                .addEncodedPathSegment("userclass")
                .addEncodedPathSegment(str)
                .build()

            val jsonBody = """{"classId": ${currentClassId.toString()}}"""
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = jsonBody.toRequestBody(mediaType)

            val token = prefs.token

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .header("satoken", "$token")
                .build()

            try {
                val response = client.newCall(request).execute()
                currentClassId?.let { getClassInfo(it) }
            } catch (e: IOException) {
                _errorMessage.postValue("网络请求失败: ${e.message}")
            }
        }
    }

    fun queryTeacherClasses() {
        launchOnIO {
            val client = OkHttpClient()
            val userId = prefs.userId
            val url = HttpUrl.Builder()
                .scheme("http")
                .host(baseurl)
                .port(8888)
                .addEncodedPathSegment("class")
                .addEncodedPathSegment("queryMyClasses")
                .addQueryParameter("teacherId", userId.toString())
                .build()

            val token = prefs.token

            val request = Request.Builder()
                .url(url)
                .get()
                .header("satoken", "$token")
                .build()

            try {
                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val resBody = response.body?.string()
                    val responseObj = gson.fromJson(resBody, ClassInfoResponse::class.java)
                    val classList = responseObj.data
                    _classInfoList.postValue(classList)

                    if (!classList.isNullOrEmpty()) {
                        val classId = classList[0].classId
                        currentClassId = classId
                        classId?.let { getClassInfo(it) }
                    }
                } else {
                    _errorMessage.postValue("请求失败")
                }
            } catch (e: IOException) {
                _errorMessage.postValue("client失败: ${e.message}")
            }
        }
    }
}
