package com.example.teachertestwork.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import org.jxxy.debug.common.base.BaseViewModel
import org.json.JSONObject
import java.io.IOException

class CreateTestWorkViewModel : BaseViewModel() {

    private val client = OkHttpClient()

    private val _postResult = MutableLiveData<PostState>()
    val postResult: LiveData<PostState> = _postResult

    fun postTestWork(json: JSONObject) {
        val url = "http://47.121.185.247:8888/testWork/createTestWork"

        val requestBody = RequestBody.create("application/json; charset=utf-8".toMediaType(), json.toString())

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                _postResult.postValue(PostState.Error(e.message ?: "请求失败"))
            }

            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                if (response.isSuccessful) {
                    _postResult.postValue(PostState.Success)
                } else {
                    _postResult.postValue(PostState.Error("请求失败"))
                }
            }
        })
    }
}

sealed class PostState {
    data object Success : PostState()
    data class Error(val message: String) : PostState()
}
