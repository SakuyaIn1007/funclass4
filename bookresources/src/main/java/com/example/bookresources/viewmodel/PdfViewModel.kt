package com.example.bookresources.viewmodel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import okhttp3.Request
import org.jxxy.debug.common.base.BaseViewModel
import org.jxxy.debug.common.network.ApiClient
import org.jxxy.debug.common.data.PreferencesManager
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class PdfViewModel(private val prefs: PreferencesManager) : BaseViewModel() {

    private val _downloadComplete = MutableLiveData<Boolean>()
    val downloadComplete: LiveData<Boolean> = _downloadComplete

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun downloadPdf(context: Context, pdfUrl: String, fileName: String) {
        val pdfFile = File(context.filesDir, fileName)
        if (pdfFile.exists()) {
            _downloadComplete.postValue(true)
            return
        }

        launchOnIO {
            try {
                val request = Request.Builder().url(pdfUrl).build()
                val response = ApiClient.client.newCall(request).execute()
                if (response.isSuccessful) {
                    response.body?.byteStream()?.use { inputStream ->
                        FileOutputStream(pdfFile).use { outputStream ->
                            val buffer = ByteArray(4096)
                            var bytesRead: Int
                            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                                outputStream.write(buffer, 0, bytesRead)
                            }
                        }
                    }
                    _downloadComplete.postValue(true)
                } else {
                    _error.postValue("下载失败: HTTP ${response.code}")
                }
            } catch (e: IOException) {
                _error.postValue("下载失败: ${e.message}")
            }
        }
    }
}
