package org.jxxy.debug.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody
import org.jxxy.debug.Entity.ClassInfoResponse
import org.jxxy.debug.Entity.LoadInformationData
import org.jxxy.debug.Entity.LoadInformationResponse
import org.jxxy.debug.common.base.BaseViewModel
import org.jxxy.debug.common.network.ApiClient
import org.jxxy.debug.common.data.PreferencesManager
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class LoadInformViewModel(private val prefs: PreferencesManager) : BaseViewModel() {

    private val gson = Gson()

    private val _classes = MutableLiveData<List<String>>()
    val classes: LiveData<List<String>> = _classes

    private val _uploadResult = MutableLiveData<LoadInformationResponse?>()
    val uploadResult: LiveData<LoadInformationResponse?> = _uploadResult

    private val _uploadError = MutableLiveData<String?>()
    val uploadError: LiveData<String?> = _uploadError

    fun fetchClasses() {
        launchOnIO {
            try {
                val token = prefs.token
                val senderId = prefs.userId
                val url = HttpUrl.Builder()
                    .scheme(ApiClient.SCHEME)
                    .host(ApiClient.BASE_HOST)
                    .port(ApiClient.BASE_PORT)
                    .addEncodedPathSegment("class")
                    .addEncodedPathSegment("queryMyClasses")
                    .addQueryParameter("teacherId", senderId.toString())
                    .build()
                val request = Request.Builder()
                    .url(url)
                    .get()
                    .header("satoken", token ?: "")
                    .build()
                val response = ApiClient.client.newCall(request).execute()
                if (response.isSuccessful) {
                    val responseData = response.body?.string()
                    if (responseData != null) {
                        val responseObject = gson.fromJson(responseData, ClassInfoResponse::class.java)
                        val classInfoList = responseObject.data
                        val list = mutableListOf<String>()
                        classInfoList.forEach { classInfo ->
                            list.add(classInfo.className)
                        }
                        _classes.postValue(list)
                    }
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    fun uploadNotice(information: LoadInformationData) {
        launchOnIO {
            try {
                val token = prefs.token
                val senderId = prefs.userId

                val requestBody = JSONObject()
                information.teacherId = senderId
                requestBody.put("teacherId", information.teacherId)
                requestBody.put("message", information.message)
                requestBody.put("startTime", formatDateToISO8601(information.startTime))
                requestBody.put("noticeType", information.noticeType)
                requestBody.put("noticeTitle", information.noticeTitle)
                requestBody.put("classes", JSONArray(information.classes))

                val mediaType = "application/json; charset=utf-8".toMediaType()
                val body = RequestBody.create(mediaType, requestBody.toString())

                val request = Request.Builder()
                    .url("http://47.121.185.247:8888/notice/uploading")
                    .post(body)
                    .header("satoken", token)
                    .build()

                val response = ApiClient.client.newCall(request).execute()
                val responseBody = response.body?.string()
                if (response.isSuccessful && responseBody != null) {
                    val loadResponse = gson.fromJson(responseBody, LoadInformationResponse::class.java)
                    if (loadResponse.code == 200) {
                        _uploadResult.postValue(loadResponse)
                    } else {
                        _uploadError.postValue("上传失败")
                    }
                } else {
                    _uploadError.postValue("服务器返回错误: $responseBody")
                }
            } catch (e: IOException) {
                _uploadError.postValue("上传失败，请检查网络连接")
            }
        }
    }

    private fun formatDateToISO8601(date: Date): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(date)
    }
}
