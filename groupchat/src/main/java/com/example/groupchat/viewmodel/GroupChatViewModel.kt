package com.example.groupchat.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.groupchat.pojo.ClassInfo
import com.example.groupchat.pojo.ClassResponse
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.Request
import org.jxxy.debug.common.base.BaseViewModel
import org.jxxy.debug.common.network.ApiClient
import org.jxxy.debug.common.data.PreferencesManager
import java.io.IOException

class GroupChatViewModel(private val prefs: PreferencesManager) : BaseViewModel() {

    private val gson = Gson()
    private val client = ApiClient.client

    private val _classInfoList = MutableLiveData<List<ClassInfo>>()
    val classInfoList: LiveData<List<ClassInfo>> = _classInfoList

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadClassList() {
        launchOnIO {
            try {
                _isLoading.postValue(true)
                val token = prefs.token
                val url = HttpUrl.Builder()
                    .scheme("http")
                    .host(ApiClient.BASE_HOST)
                    .port(ApiClient.BASE_PORT)
                    .addEncodedPathSegment("userclass")
                    .addEncodedPathSegment("getMyTimetable")
                    .build()
                val request = Request.Builder()
                    .url(url)
                    .get()
                    .header("satoken", token)
                    .build()
                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val resBody = response.body?.string()
                    val responseObject = gson.fromJson(resBody, ClassResponse::class.java)
                    val classInfos = responseObject.data
                    val list = classInfos.map {
                        ClassInfo(it.classId, it.className, it.subject)
                    }
                    withContext(Dispatchers.Main) {
                        _classInfoList.value = list
                    }
                }
            } catch (e: IOException) {
                // Network error
            } finally {
                _isLoading.postValue(false)
            }
        }
    }
}
