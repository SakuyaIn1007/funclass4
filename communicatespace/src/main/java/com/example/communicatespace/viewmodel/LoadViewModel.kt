package com.example.communicatespace.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.communicatespace.pojo.CommunicateInfo
import com.example.communicatespace.pojo.LoadResponse
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.Request
import okhttp3.RequestBody
import org.jxxy.debug.common.base.BaseViewModel
import org.jxxy.debug.common.network.ApiClient
import org.jxxy.debug.common.data.PreferencesManager
import java.io.File
import java.io.IOException

class LoadViewModel(private val prefs: PreferencesManager) : BaseViewModel() {

    private val gson = Gson()

    private val _uploadResult = MutableLiveData<LoadResponse?>()
    val uploadResult: LiveData<LoadResponse?> = _uploadResult

    private val _uploadError = MutableLiveData<String?>()
    val uploadError: LiveData<String?> = _uploadError

    fun uploadCommunication(communicateInfo: CommunicateInfo, fileList: List<File>) {
        launchOnIO {
            try {
                val json = gson.toJson(communicateInfo)
                val fileMediaType = "application/octet-stream".toMediaType()

                val multipartBuilder = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("communication", json)

                for (file in fileList) {
                    val fileBody: RequestBody = RequestBody.create(fileMediaType, file)
                    multipartBuilder.addFormDataPart("fileList", file.name, fileBody)
                }

                val requestBody = multipartBuilder.build()
                val token = prefs.token

                val request = Request.Builder()
                    .url("http://47.121.185.247:8888/communication/uploading")
                    .post(requestBody)
                    .header("satoken", token)
                    .build()

                val response = ApiClient.client.newCall(request).execute()
                val responseBody = response.body?.string()
                if (response.isSuccessful) {
                    val loadResponse = gson.fromJson(responseBody, LoadResponse::class.java)
                    _uploadResult.postValue(loadResponse)
                } else {
                    _uploadError.postValue("服务器返回错误: $responseBody")
                }
            } catch (e: IOException) {
                _uploadError.postValue("上传失败，请检查网络连接")
            }
        }
    }
}
