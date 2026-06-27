package com.example.teachertestwork.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import org.jxxy.debug.common.base.BaseViewModel
import org.json.JSONObject
import java.io.IOException

class UpLoadViewModel : BaseViewModel() {

    private val client = OkHttpClient()

    private val _uploadResult = MutableLiveData<UploadState>()
    val uploadResult: LiveData<UploadState> = _uploadResult

    fun uploadQuestion(json: JSONObject) {
        val url = "http://47.121.185.247:8888/question/upload"
        val mediaType = "application/json; charset=utf-8".toMediaTypeOrNull()
        val body = RequestBody.create(mediaType, json.toString())

        val request = Request.Builder()
            .url(url)
            .post(body)
            .build()

        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                _uploadResult.postValue(UploadState.Error("上传失败，请再次尝试"))
            }

            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                if (response.isSuccessful) {
                    _uploadResult.postValue(UploadState.Success("题目上传成功"))
                } else {
                    _uploadResult.postValue(UploadState.Error("上传失败，请再次尝试"))
                }
            }
        })
    }
}

sealed class UploadState {
    data class Success(val message: String) : UploadState()
    data class Error(val message: String) : UploadState()
}
