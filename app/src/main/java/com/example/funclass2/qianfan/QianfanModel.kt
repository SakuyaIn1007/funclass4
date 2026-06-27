package com.example.funclass2.qianfan

import android.util.Log
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

class QianfanModel {
    //可选模型
    private val modelArrayList = listOf("ernie-lite-8k");
    //固定
    private val API_KEY = "ZEZf3Oi6RjZ6uK1DSmKXPLR8"
    private val SECRET_KEY = "ITNsC95ViYwati2dRaQ7ZTRj6FBv7QgZ"
    private val MODEL = modelArrayList.get(0)
    private val TAG = "---"

    private val client: OkHttpClient = OkHttpClient().newBuilder().build()
    private lateinit var messages: JSONArray
    //最大存储长度
    private val maxSize = 10
    //储存JSONArray中的数据
    private var priorMessages:String?=null

    private lateinit var deferredResult: CompletableDeferred<String>
    @Throws(IOException::class)
    suspend fun main(userMessage: String):String {
        Log.e("aaa", "model: $MODEL")
        deferredResult = CompletableDeferred()
        // 使用协程作用域执行异步操作
        withContext(Dispatchers.IO) {
            try {
                val accessToken = getAccessToken() // 获取 Access Token
                // 构建请求体
                val json = JSONObject()
                if(priorMessages==null){
                    messages = JSONArray()
                }else{
                    messages = JSONArray(priorMessages)
                }
                Log.e(TAG, messages.toString() )
                var messageObject = JSONObject()
                messageObject.put("role", "user")
                messageObject.put("content", userMessage)
                add(messageObject)
//                messages.put(messageObject)

                json.put("messages", messages)
                json.put("temperature", 0.95)
                json.put("top_p", 0.7)
                json.put("penalty_score", 1)

                val mediaType = "application/json; charset=utf-8".toMediaTypeOrNull()
                val body = json.toString().toRequestBody(mediaType)

                // 构建请求
                val request = Request.Builder()
                    .url("https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/$MODEL?access_token=$accessToken")
                    .post(body)
                    .addHeader("Content-Type", "application/json")
                    .build()

                // 发起异步请求
                client.newCall(request).enqueue(object : Callback {
                    override fun onFailure(call: Call, e: IOException) {
                        // 处理请求失败的情况，比如网络错误
                        e.printStackTrace()
                        deferredResult.completeExceptionally(e)
                    }

                    override fun onResponse(call: Call, response: Response) {
                        // 处理请求成功的情况，获取响应数据
                        val responseData = response.body?.string()
                        // 在这里处理响应数据，比如更新 UI
                        Log.e(TAG, responseData.toString())
                        // 解析 JSON 数据
                        val jsonResponse = JSONObject(responseData ?: "")
                        // 获取 "result" 字段的值
                        val result = jsonResponse.optString("result", "")

                        messageObject = JSONObject()
                        messageObject.put("role", "assistant")
                        messageObject.put("content", result)
                        add(messageObject)
//                        messages.put(messageObject)

                        //保存JSONArray历史记录
                        priorMessages=messages.toString()

                        deferredResult.complete(result)
                    }
                })
            } catch (e: IOException) {
                // 处理获取 Access Token 失败的情况
                e.printStackTrace()
                deferredResult.completeExceptionally(e)
            }
        }
        return deferredResult.await()
    }

    /**
     * 从用户的AK，SK生成鉴权签名（Access Token）
     *
     * @return 鉴权签名（Access Token）
     * @throws IOException IO异常
     */
    @Throws(IOException::class)
    suspend fun getAccessToken(): String {
        val mediaType = "application/x-www-form-urlencoded".toMediaTypeOrNull()
        val requestBody =
            "grant_type=client_credentials&client_id=$API_KEY&client_secret=$SECRET_KEY".toRequestBody(
                mediaType
            )
        val request = Request.Builder()
            .url("https://aip.baidubce.com/oauth/2.0/token")
            .post(requestBody)
            .addHeader("Content-Type", "application/x-www-form-urlencoded")
            .build()

        return withContext(Dispatchers.IO) {
            try {
                val response = client.newCall(request).execute()
                val responseData = response.body?.string()

                // 处理请求成功的情况，获取响应数据
                JSONObject(responseData ?: "").getString("access_token")
            } catch (e: IOException) {
                // 处理请求失败的情况，比如网络错误
                e.printStackTrace()
                throw e // 抛出异常以便调用者处理
            }
        }
    }

    private fun add(element: JSONObject) {
        if (messages.length() >= maxSize) {
            removeOldest()
        }
        messages.put(element)
    }
    private fun removeOldest() {
        // 定义需要删除的元素数量
        val elementsToRemove = 2
        // 初始化最旧的索引和时间
        val oldestIndices = mutableListOf<Int>()
        val oldestTimes = mutableListOf<Long>()
        repeat(elementsToRemove) {
            oldestIndices.add(0)
            oldestTimes.add(Long.MAX_VALUE)
        }
        // 找到最旧的两个元素
        for (i in 0 until messages.length()) {
            val jsonObject = messages.getJSONObject(i)
            val timestamp = jsonObject.optLong("timestamp", Long.MAX_VALUE)
            for (j in 0 until elementsToRemove) {
                if (timestamp < oldestTimes[j]) {
                    oldestTimes[j] = timestamp
                    oldestIndices[j] = i
                    break // 找到更早的时间就跳出内层循环
                }
            }
        }
        // 删除最旧的两个元素
        for (index in oldestIndices) {
            messages.remove(index)
        }
    }
}