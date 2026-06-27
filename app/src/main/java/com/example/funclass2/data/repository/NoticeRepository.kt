package com.example.funclass2.data.repository

import android.util.Log
import com.example.funclass2.data.remote.ApiClient
import com.example.funclass2.pojo.Notice
import com.example.funclass2.pojo.NoticesResponse
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.Request
import java.io.IOException

class NoticeRepository {

    private val gson = Gson()
    private val client = ApiClient.client
    private val tag = "NoticeRepository"

    suspend fun getNotices(userId: Int): Result<List<Notice>> {
        return withContext(Dispatchers.IO) {
            try {
                val url = HttpUrl.Builder()
                    .scheme(ApiClient.SCHEME)
                    .host(ApiClient.BASE_HOST)
                    .port(ApiClient.BASE_PORT)
                    .addEncodedPathSegment("notice")
                    .addEncodedPathSegment("getNotices")
                    .addQueryParameter("userId", userId.toString())
                    .build()

                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()

                if (response.isSuccessful) {
                    val resBody = response.body?.string()
                    val noticesResponse = gson.fromJson(resBody, NoticesResponse::class.java)
                    Result.success(noticesResponse.data.notices)
                } else {
                    Result.failure(IOException("HTTP ${response.code}"))
                }
            } catch (e: Exception) {
                Log.e(tag, "getNotices failed", e)
                Result.failure(e)
            }
        }
    }
}
