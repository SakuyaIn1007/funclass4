package com.example.funclass2.data.repository

import android.util.Log
import com.example.funclass2.data.local.PreferencesManager
import com.example.funclass2.data.remote.ApiClient
import com.example.funclass2.pojo.TestWork
import com.example.funclass2.pojo.TestWorkResponse
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.Request
import java.io.IOException

class HomeworkRepository(private val prefs: PreferencesManager) {

    private val gson = Gson()
    private val client = ApiClient.client
    private val tag = "HomeworkRepository"

    suspend fun getHomework(): Result<List<TestWork>> {
        return withContext(Dispatchers.IO) {
            try {
                val url = HttpUrl.Builder()
                    .scheme(ApiClient.SCHEME)
                    .host(ApiClient.BASE_HOST)
                    .port(ApiClient.BASE_PORT)
                    .addEncodedPathSegment("testWork")
                    .addEncodedPathSegment("getMyTestWork")
                    .build()

                val token = prefs.token
                val request = Request.Builder()
                    .header("satoken", token)
                    .url(url)
                    .build()

                val response = client.newCall(request).execute()

                if (response.isSuccessful) {
                    val resBody = response.body?.string()
                    val testWorkResponse = gson.fromJson(resBody, TestWorkResponse::class.java)
                    if (testWorkResponse.code == 200) {
                        Result.success(testWorkResponse.data)
                    } else {
                        Result.success(emptyList())
                    }
                } else {
                    Result.failure(IOException("HTTP ${response.code}"))
                }
            } catch (e: Exception) {
                Log.e(tag, "getHomework failed", e)
                Result.failure(e)
            }
        }
    }
}
