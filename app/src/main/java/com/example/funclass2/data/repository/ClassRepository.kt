package com.example.funclass2.data.repository

import android.util.Log
import com.example.funclass2.data.local.PreferencesManager
import com.example.funclass2.data.remote.ApiClient
import com.example.funclass2.pojo.Classes
import com.example.funclass2.pojo.TimeTableResponse
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.Request
import java.io.IOException

class ClassRepository(private val prefs: PreferencesManager) {

    private val gson = Gson()
    private val client = ApiClient.client
    private val tag = "ClassRepository"

    suspend fun getTimetable(): Result<List<Classes>> {
        return withContext(Dispatchers.IO) {
            try {
                val url = HttpUrl.Builder()
                    .scheme(ApiClient.SCHEME)
                    .host(ApiClient.BASE_HOST)
                    .port(ApiClient.BASE_PORT)
                    .addEncodedPathSegment("userclass")
                    .addEncodedPathSegment("getMyTimetable")
                    .build()

                val token = prefs.token
                val request = Request.Builder()
                    .header("satoken", token)
                    .url(url)
                    .build()

                val response = client.newCall(request).execute()

                if (response.isSuccessful) {
                    val resBody = response.body?.string()
                    val timetableResponse = gson.fromJson(resBody, TimeTableResponse::class.java)
                    if (timetableResponse.code == 200) {
                        Result.success(timetableResponse.data)
                    } else {
                        Result.success(emptyList())
                    }
                } else {
                    Result.failure(IOException("HTTP ${response.code}"))
                }
            } catch (e: Exception) {
                Log.e(tag, "getTimetable failed", e)
                Result.failure(e)
            }
        }
    }
}
