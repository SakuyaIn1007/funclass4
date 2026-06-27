package com.example.funclass2.data.repository

import android.util.Log
import com.example.funclass2.data.local.PreferencesManager
import com.example.funclass2.data.remote.ApiClient
import com.example.funclass2.pojo.LoginResponse
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody
import org.json.JSONObject
import java.io.IOException

class UserRepository(private val prefs: PreferencesManager) {

    private val gson = Gson()
    private val client = ApiClient.client
    private val tag = "UserRepository"

    suspend fun login(username: String, password: String): Result<LoginResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val url = HttpUrl.Builder()
                    .scheme(ApiClient.SCHEME)
                    .host(ApiClient.BASE_HOST)
                    .port(ApiClient.BASE_PORT)
                    .addEncodedPathSegment("user")
                    .addEncodedPathSegment("login")
                    .addQueryParameter("username", username)
                    .addQueryParameter("password", password)
                    .build()

                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()

                if (response.isSuccessful) {
                    var satoken = ""
                    val cookies = response.headers("Set-Cookie")
                    for (cookie in cookies) {
                        if (cookie.startsWith("satoken=")) {
                            satoken = cookie.split(";")[0].split("=")[1]
                        }
                    }

                    val resBody = response.body?.string()
                    val loginResponse = gson.fromJson(resBody, LoginResponse::class.java)

                    if (loginResponse.code == 200) {
                        val data = loginResponse.data
                        if (data != null) {
                            prefs.saveLoginInfo(
                                data.username, data.realName, data.userId,
                                data.userRole, data.headimg, satoken, data.phone
                            )
                        }
                        Result.success(loginResponse)
                    } else {
                        Result.failure(Exception(loginResponse.message))
                    }
                } else {
                    Result.failure(IOException("HTTP ${response.code}"))
                }
            } catch (e: Exception) {
                Log.e(tag, "login failed", e)
                Result.failure(e)
            }
        }
    }

    suspend fun register(
        username: String,
        password: String,
        realName: String,
        phone: String,
        userRole: String
    ): Result<LoginResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val requestBody = JSONObject()
                requestBody.put("userName", username)
                requestBody.put("password", password)
                requestBody.put("realName", realName)
                requestBody.put("phone", phone)
                requestBody.put("userRole", userRole)

                val mediaType = "application/json; charset=utf-8".toMediaType()
                val body = RequestBody.create(mediaType, requestBody.toString())

                val request = Request.Builder()
                    .url("${ApiClient.SCHEME}://${ApiClient.BASE_HOST}:${ApiClient.BASE_PORT}/user/register")
                    .post(body)
                    .build()

                val response = client.newCall(request).execute()
                val responseBody = response.body?.string()

                if (response.isSuccessful) {
                    val loginResponse = gson.fromJson(responseBody, LoginResponse::class.java)
                    if (loginResponse.code == 200) {
                        Result.success(loginResponse)
                    } else {
                        Result.failure(Exception(loginResponse.message))
                    }
                } else {
                    Result.failure(IOException("注册失败: $responseBody"))
                }
            } catch (e: Exception) {
                Log.e(tag, "register failed", e)
                Result.failure(e)
            }
        }
    }

    fun logout() {
        prefs.logout()
    }

    fun isLoggedIn(): Boolean = prefs.isLoggedIn
}
