package com.example.groupchat.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.groupchat.Message
import com.example.groupchat.pojo.ChatsResponse
import com.example.groupchat.pojo.MessageResponse
import com.example.groupchat.pojo.MessageResponseDeserializer
import com.example.groupchat.pojo.SendMessageInfo
import com.example.groupchat.pojo.WebSocketMessage
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.jxxy.debug.common.base.BaseViewModel
import org.jxxy.debug.common.network.ApiClient
import org.jxxy.debug.common.data.PreferencesManager
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class ChatViewModel(private val prefs: PreferencesManager) : BaseViewModel() {

    private val gson = GsonBuilder()
        .registerTypeAdapter(MessageResponse::class.java, MessageResponseDeserializer())
        .create()

    private val client = ApiClient.client

    private var groupId: String? = null
    private var senderId = 0
    private var webSocket: WebSocket? = null

    private val messageList = mutableListOf<Message>()

    private val _messages = MutableLiveData<List<Message>>()
    val messages: LiveData<List<Message>> = _messages

    private val _connectionStatus = MutableLiveData<Boolean>()
    val connectionStatus: LiveData<Boolean> = _connectionStatus

    fun init(groupId: String?, senderId: Int) {
        this.groupId = groupId
        this.senderId = senderId
        _messages.value = messageList
    }

    fun getGroupChats() {
        launchOnIO {
            try {
                val token = prefs.token
                val url = HttpUrl.Builder()
                    .scheme("http")
                    .host(ApiClient.BASE_HOST)
                    .port(ApiClient.BASE_PORT)
                    .addEncodedPathSegment("chat")
                    .addEncodedPathSegment("getGroupChats")
                    .addQueryParameter("classId", groupId)
                    .build()
                val request = Request.Builder()
                    .url(url)
                    .get()
                    .header("satoken", token)
                    .build()
                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val resBody = response.body?.string()
                    val classResponse = gson.fromJson(resBody, ChatsResponse::class.java)
                    val data = classResponse.data
                    val chats = data.chats
                    chats.forEach { messageInfo ->
                            var isSent = false
                            var headImg: String
                            if (messageInfo.senderId == senderId) isSent = true
                            if (messageInfo.headImg.isNullOrEmpty()) {
                                headImg = "https://gd-hbimg.huaban.com/e31c65d6e91f54ebc43af8cdf5bbbe27ea94d958452b-I06IS4_fw658"
                            } else {
                                headImg = messageInfo.headImg
                            }
                            val message = Message(
                                headImg,
                                messageInfo.realName,
                                messageInfo.message,
                                isSent
                            )
                            messageList.add(message)
                        }
                    withContext(Dispatchers.Main) {
                        _messages.value = messageList
                    }
                }
            } catch (e: IOException) {
                // Network error - handled silently
            }
        }
    }

    fun connectWebSocket() {
        val request = Request.Builder()
            .url("ws://${ApiClient.BASE_HOST}:${ApiClient.BASE_PORT}/ws/groupChat/$groupId")
            .build()
        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                _connectionStatus.postValue(true)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                val messageInfo = gson.fromJson(text, WebSocketMessage::class.java)
                val message = Message(
                    messageInfo.headImg,
                    messageInfo.realName,
                    messageInfo.message,
                    messageInfo.senderId == senderId
                )
                if (!message.isSentByUser) {
                    messageList.add(message)
                    _messages.postValue(ArrayList(messageList))
                }
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                _connectionStatus.postValue(false)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                _connectionStatus.postValue(false)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                _connectionStatus.postValue(false)
            }
        })
    }

    fun disconnectWebSocket() {
        webSocket?.close(1000, "View model destroyed")
        webSocket = null
    }

    fun sendMessage(webSocketMessage: WebSocketMessage) {
        val messageJson = gson.toJson(webSocketMessage)
        webSocket?.send(messageJson)
    }

    fun saveMessage(sendMessageInfo: SendMessageInfo) {
        launchOnIO {
            try {
                val token = prefs.token
                val requestBody = JSONObject()
                requestBody.put("senderId", sendMessageInfo.senderId)
                requestBody.put("message", sendMessageInfo.message)
                requestBody.put("time", formatDateToISO8601(sendMessageInfo.time))
                requestBody.put("groupId", sendMessageInfo.groupId?.toInt())

                val mediaType = "application/json; charset=utf-8".toMediaType()
                val body = requestBody.toString().toRequestBody(mediaType)

                val request = Request.Builder()
                    .url("http://${ApiClient.BASE_HOST}:${ApiClient.BASE_PORT}/chat/saveChat")
                    .post(body)
                    .header("satoken", token)
                    .build()

                val response = client.newCall(request).execute()
                val responseBody = response.body?.string()
                if (response.isSuccessful) {
                    val loadResponse = gson.fromJson(responseBody, MessageResponse::class.java)
                    if (loadResponse.code == 200) {
                        // save successful
                    }
                }
            } catch (e: IOException) {
                // Network error - handled silently
            }
        }
    }

    private fun formatDateToISO8601(date: Date): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(date)
    }

    override fun onCleared() {
        super.onCleared()
        disconnectWebSocket()
    }
}
