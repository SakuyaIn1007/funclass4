package com.example.classroom.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.classroom.comment.Comment
import com.example.classroom.websocket.WebSocketClient
import com.example.classroom.websocket.WebSocketMessage
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.Response
import org.jxxy.debug.common.base.BaseViewModel
import java.io.File
import java.io.IOException


//
data class SignInRequestEvent(
    val teacherName: String,
    val signInText: String,
    val uuid: String
)

//问题清单
data class QuizRequestEvent(
    val teacherName: String,
    val question: String,
    val uuid: String,
    val answer: String?,
    val options: List<String>
)

data class ClassEndEvent(
    val className: String?,
    val realName: String?,
    val isCheckIn: Boolean,
    val quizCount: Int,
    val quizRightCount: Int,
    val activityLevel: Int,
    val screenshotList: List<String>
)

class ClassroomViewModel : BaseViewModel() {

    private var webSocketClient: WebSocketClient? = null
    private val gson = Gson()

    private var realName: String? = null
    private var classId = 0
    var userId = 0
    var CheckInUUID: String? = null
    var MultipleUUID: String? = null
    var MultipleAnswer: String? = null

    private val _screenshotList = mutableListOf<String>()
    val screenshotList: List<String> get() = _screenshotList

    private val _comments = MutableLiveData<MutableList<Comment>>(mutableListOf())
    val comments: LiveData<MutableList<Comment>> = _comments

    private val _signInEvent = MutableLiveData<SignInRequestEvent?>()
    val signInEvent: LiveData<SignInRequestEvent?> = _signInEvent

    private val _quizEvent = MutableLiveData<QuizRequestEvent?>()
    val quizEvent: LiveData<QuizRequestEvent?> = _quizEvent

    private val _classEndEvent = MutableLiveData<ClassEndEvent?>()
    val classEndEvent: LiveData<ClassEndEvent?> = _classEndEvent

    private val _isCheckIn = MutableLiveData(false)
    val isCheckIn: LiveData<Boolean> = _isCheckIn

    private val _quizCount = MutableLiveData(0)
    val quizCount: LiveData<Int> = _quizCount

    private val _quizRightCount = MutableLiveData(0)
    val quizRightCount: LiveData<Int> = _quizRightCount

    private val _activityLevel = MutableLiveData(0)
    val activityLevel: LiveData<Int> = _activityLevel

    fun initialize(classId: Int, userId: Int, realName: String?) {
        this.classId = classId
        this.userId = userId
        this.realName = realName
        connectWebSocket()
    }

    private fun connectWebSocket() {
        val wsUrl = "ws://47.121.185.247:8888/websocket/classroom/$classId"
        webSocketClient = WebSocketClient(wsUrl)
        webSocketClient?.setOnMessageReceivedListener { message ->
            handleIncomingMessage(message)
        }
    }

    fun addScreenshotPath(path: String) {
        _screenshotList.add(path)
    }

    fun getActivityLevelValue(): Int = _activityLevel.value ?: 0

    fun incrementActivityLevel() {
        _activityLevel.value = (_activityLevel.value ?: 0) + 1
    }

    fun incrementQuizRightCount() {
        _quizRightCount.value = (_quizRightCount.value ?: 0) + 1
    }

    fun sendComment(sender: String?, content: String) {
        val message = """{
            "type": "CLASS_COMMENT",
            "sender": "$sender",
            "content": "$content"
        }"""
        webSocketClient?.sendMessage(message)
    }

    fun sendLike(sender: String?) {
        val message = """{
            "type": "CLASS_COMMENT",
            "sender": "$sender",
            "content": "给老师点了一个赞👍"
        }"""
        webSocketClient?.sendMessage(message)
    }

    fun sendCheckIn(sender: String?, uuid: String?) {
        val checkInMessage = """{
            "type": "SIGN_IN",
            "sender": "$sender",
            "content": "签到",
            "uuid": "$uuid"
        }"""
        webSocketClient?.sendMessage(checkInMessage)
        _isCheckIn.value = true
    }

    fun sendQuizAnswer(sender: String?, selectedAnswer: String?, uuid: String?) {
        val message = """{
            "type": "ANSWER",
            "sender": "$sender",
            "content": "$selectedAnswer",
            "uuid": "$uuid"
        }"""
        webSocketClient?.sendMessage(message)
    }

    fun sendRaiseHand(sender: String?) {
        val message = """{
            "type": "CLASS_COMMENT",
            "sender": "$sender",
            "content": "举手🙋"
        }"""
        webSocketClient?.sendMessage(message)
    }

    fun uploadBitmap(file: File, userId: Int) {
        launchOnIO {
            try {
                val client = OkHttpClient()
                val requestBody = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("file", file.name, file.asRequestBody("image/png".toMediaTypeOrNull()))
                    .build()
                val request = Request.Builder()
                    .url("http://47.121.185.247:8888/userreview/saveDifficulty?userReview=$userId")
                    .post(requestBody)
                    .build()
                client.newCall(request).enqueue(object : Callback {
                    override fun onFailure(call: Call, e: IOException) {
                        Log.e("Upload", "Upload failed: ${e.message}")
                    }

                    override fun onResponse(call: Call, response: Response) {
                        if (response.isSuccessful) {
                            Log.d("Upload", "Upload successful")
                        } else {
                            Log.e("Upload", "Upload failed: ${response.code}")
                        }
                    }
                })
            } catch (e: Exception) {
                Log.e("Upload", "Upload error: ${e.message}")
            }
        }
    }

    fun resetSignInEvent() {
        _signInEvent.value = null
    }

    fun resetQuizEvent() {
        _quizEvent.value = null
    }

    fun resetClassEndEvent() {
        _classEndEvent.value = null
    }

    private fun handleIncomingMessage(message: String) {
        try {
            val commentMessage = gson.fromJson(message, WebSocketMessage::class.java)
            when (commentMessage.type) {
                "CLASS_COMMENT" -> {
                    val comment = Comment(commentMessage.sender, commentMessage.content)
                    val currentList = _comments.value ?: mutableListOf()
                    currentList.add(comment)
                    _comments.value = currentList
                }
                "SIGN_IN_REQUEST" -> {
                    CheckInUUID = commentMessage.uuid
                    _signInEvent.value = SignInRequestEvent(
                        teacherName = commentMessage.sender,
                        signInText = commentMessage.content ?: "",
                        uuid = commentMessage.uuid ?: ""
                    )
                }
                "QUESTION_MULTIPLE_CHOICE" -> {
                    _quizCount.value = (_quizCount.value ?: 0) + 1
                    MultipleUUID = commentMessage.uuid
                    MultipleAnswer = commentMessage.answer
                    _quizEvent.value = QuizRequestEvent(
                        teacherName = commentMessage.sender,
                        question = commentMessage.content,
                        uuid = commentMessage.uuid ?: "",
                        answer = commentMessage.answer,
                        options = commentMessage.options
                    )
                }
                "CLASS_END" -> {
                    _classEndEvent.value = ClassEndEvent(
                        className = null,
                        realName = realName,
                        isCheckIn = _isCheckIn.value ?: false,
                        quizCount = _quizCount.value ?: 0,
                        quizRightCount = _quizRightCount.value ?: 0,
                        activityLevel = _activityLevel.value ?: 0,
                        screenshotList = _screenshotList.toList()
                    )
                }
            }
        } catch (e: JsonSyntaxException) {
            Log.e("ClassroomViewModel", "JSON parse error: ${e.message}")
        }
    }

    override fun onCleared() {
        super.onCleared()
        webSocketClient?.close()
    }
}
