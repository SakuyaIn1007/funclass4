package org.jxxy.debug.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import okhttp3.HttpUrl
import okhttp3.Request
import org.jxxy.debug.Entity.Notice
import org.jxxy.debug.Entity.NoticeResponse
import org.jxxy.debug.common.base.BaseViewModel
import org.jxxy.debug.common.network.ApiClient
import org.jxxy.debug.common.data.PreferencesManager
import java.io.IOException

class InformViewModel(private val prefs: PreferencesManager) : BaseViewModel() {

    private val gson = Gson()

    private val _noticeMap = MutableLiveData<Map<String, List<Notice>>>()
    val noticeMap: LiveData<Map<String, List<Notice>>> = _noticeMap

    private val _allNotices = MutableLiveData<List<Notice>>()
    val allNotices: LiveData<List<Notice>> = _allNotices

    private val _noticesLoaded = MutableLiveData<Pair<List<Notice>, Map<String, List<Notice>>>>()
    val noticesLoaded: LiveData<Pair<List<Notice>, Map<String, List<Notice>>>> = _noticesLoaded

    fun fetchNotices() {
        launchOnIO {
            try {
                val token = prefs.token
                val senderId = prefs.userId
                val url = HttpUrl.Builder()
                    .scheme(ApiClient.SCHEME)
                    .host(ApiClient.BASE_HOST)
                    .port(ApiClient.BASE_PORT)
                    .addEncodedPathSegment("notice")
                    .addEncodedPathSegment("getNotices")
                    .addQueryParameter("userId", senderId.toString())
                    .build()
                val request = Request.Builder()
                    .url(url)
                    .get()
                    .header("satoken", token ?: "")
                    .build()
                val response = ApiClient.client.newCall(request).execute()
                if (response.isSuccessful) {
                    val body = response.body?.string()
                    if (body != null) {
                        val noticeResponse = Gson().fromJson(body, NoticeResponse::class.java)
                        if (noticeResponse.code == 200 && noticeResponse.message == "ok") {
                            val noticeMap = mutableMapOf<String, MutableList<Notice>>()
                            for (notice in noticeResponse.data.notices) {
                                noticeMap.getOrPut(notice.noticeType) { mutableListOf() }.add(notice)
                            }
                            val allList = noticeMap.values.flatten()
                            _noticesLoaded.postValue(Pair(allList, noticeMap))
                        }
                    }
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }
}
