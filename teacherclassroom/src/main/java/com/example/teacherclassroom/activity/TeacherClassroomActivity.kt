package com.example.teacherclassroom.activity

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.teacherclassroom.R
import com.example.teacherclassroom.comment.Comment
import com.example.teacherclassroom.comment.CommentAdapter
import com.example.teacherclassroom.databinding.ActivityTeacherClassroomBinding
import com.example.teacherclassroom.floatingball.CheckInPopupWindow
import com.example.teacherclassroom.floatingball.FloatingBall
import com.example.teacherclassroom.floatingball.QuizResult
import com.example.teacherclassroom.floatingball.SignInListAdapter
import com.example.teacherclassroom.popupwindow.CustomPopupWindow
import com.example.teacherclassroom.websocket.WebSocketClient
import com.example.teacherclassroom.websocket.WebSocketMessage
import com.google.android.exoplayer2.DefaultRenderersFactory
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.ui.PlayerView
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.log
import android.app.AlertDialog
import com.example.teacherclassroom.floatingball.AnswerListAdapter

class TeacherClassroomActivity : BaseActivity() ,CustomPopupWindow.OnExitClickListener,CustomPopupWindow.OnEndClassListener{

    private lateinit var binding: ActivityTeacherClassroomBinding
    private lateinit var adapter: CommentAdapter
    private lateinit var customPopupWindow: CustomPopupWindow
    private lateinit var webSocketClient: WebSocketClient
    private val SYSTEM_ALERT_WINDOW_PERMISSION_CODE = 1234
    private var checkInPopupWindow: CheckInPopupWindow? = null
    private lateinit var floatingBall: FloatingBall
    private var realName: String? = null
    private var CheckInUUID: String? = null
    private var MultipleUUID: String? = null
    private var MultipleAnswer: String? = null

    private var answerMessages: MutableList<Pair<String, Boolean>> = mutableListOf()
    private lateinit var answerListAdapter: AnswerListAdapter
    private var answerDialog: AlertDialog? = null
    private lateinit var quizAnswer: String


    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView
    private val retryDelayMillis = 500L

    private var classId=0


    private var signInMessages: MutableList<String> = mutableListOf()
    private lateinit var signInListAdapter: SignInListAdapter
    private var signInDialog: AlertDialog? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=ActivityTeacherClassroomBinding.inflate(layoutInflater)
        setContentView(binding.root)

        playerView = binding.ivPPT
        initializePlayer()


        classId = intent.getIntExtra("classId", -1)
        Log.d("sdh", "onCreate: $classId")

        val classroomPreferences = getSharedPreferences("classroom_prefs", Context.MODE_PRIVATE)
        realName = classroomPreferences.getString("realName", null) // 初始化 realName
        Log.d("sdh", "RealName in onCreate: $realName")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            startActivityForResult(intent, SYSTEM_ALERT_WINDOW_PERMISSION_CODE)
        }

        binding.rvCommentSpace.layoutManager = LinearLayoutManager(this)

        adapter = CommentAdapter(mutableListOf())
        binding.rvCommentSpace.adapter = adapter

        signInListAdapter = SignInListAdapter(signInMessages)
        answerListAdapter = AnswerListAdapter(answerMessages)


        customPopupWindow = CustomPopupWindow(this, binding.ivPPT)
        customPopupWindow.onExitClickListener=this
        customPopupWindow.onEndClassClickListener=this

        binding.ivPPT.setOnClickListener {
            if (customPopupWindow?.isShowing() == true) {
                customPopupWindow?.dismiss()
            } else {
                customPopupWindow?.show()
            }
        }

        val parentLayout = binding.ivPPT.parent as ConstraintLayout
        floatingBall = FloatingBall(this)
        floatingBall.attachToParent(binding.ivPPT)
        val layoutParams = ConstraintLayout.LayoutParams(
            ConstraintLayout.LayoutParams.WRAP_CONTENT,
            ConstraintLayout.LayoutParams.WRAP_CONTENT
        )
        parentLayout.addView(floatingBall, layoutParams)

//        floatingBall.setMultipleChoice(listOf("A.121212","B.121212","C.121212","D.121212"))

        // 初始化 WebSocket 客户端
        val wsUrl = "ws://47.121.185.247:8888/websocket/classroom/$classId"
        webSocketClient = WebSocketClient(wsUrl)

        webSocketClient.setOnMessageReceivedListener { message ->
            runOnUiThread {
                handleIncomingMessage(message)

            }
        }

        binding.ivSend.setOnClickListener {
            val commentText = binding.edInputField.text.toString()
            if (commentText.isNotBlank()) {
                val message = """{
                    "type": "CLASS_COMMENT",
                    "sender": "$realName",
                    "content": "$commentText"
                }"""
                webSocketClient.sendMessage(message)
                binding.edInputField.text.clear()
            }

        }
    }

    //签到iv_submitCheckIn按钮的点击事件，用WebSocket传给老师端
    fun onCheckInPost() {
        Toast.makeText(this, "Check-in Submitted", Toast.LENGTH_SHORT).show()
        val checkInPostMessage = """{
            "type": "SIGN_IN_REQUEST",
            "sender": "$realName",
            "content": "发起了签到"
        }"""
        webSocketClient.sendMessage(checkInPostMessage)

    }

    //老师点击iv_PostQuiz发布单选题，用WebSocket传给学生端
    fun PostQuizToStudent(QuizContent:String?,QuizAnswer:String,option1: String?,option2: String?,option3: String?,option4: String?){
        quizAnswer=QuizAnswer
        Log.d("posttostudnet", "$QuizContent $QuizAnswer $option1 $option2 $option3 $option4")
        val message = """{
            "type": "QUESTION_MULTIPLE_CHOICE",
            "sender": "$realName",
            "content": "$QuizContent",
            "options": ["$option1","$option2","$option3","$option4"],
            "answer": "$QuizAnswer"
        }"""
        webSocketClient.sendMessage(message)
    }
    private fun handleIncomingMessage(message: String) {
        val gson = Gson()
        try {
            val commentMessage = gson.fromJson(message, WebSocketMessage::class.java)
            if (commentMessage.type == "CLASS_COMMENT") {
                val comment = Comment(commentMessage.sender, commentMessage.content)
                adapter.addComment(comment)
                binding.rvCommentSpace.scrollToPosition(adapter.itemCount - 1)
            } else if (commentMessage.type == "SIGN_IN") {
                val signInMessage = commentMessage.sender + ":已签到"
                floatingBall.setCheckInContent("开始签到", signInMessage)
                addSignInMessage(signInMessage)
            } else if (commentMessage.type == "ANSWER") {
                Log.d("anssss", "handleIncomingMessage: q$quizAnswer    c${commentMessage.content}")

                val isCorrect = quizAnswer == commentMessage.content
                val resultMessage = Pair(commentMessage.sender, isCorrect)
                addAnswerMessage(resultMessage)
            }
        } catch (e: JsonSyntaxException) {
            Log.e("WebSocket", "JSON 解析错误: ${e.message}")
        }
    }

    private fun addAnswerMessage(answerMessage: Pair<String, Boolean>) {
        answerMessages.add(answerMessage)
        answerListAdapter.notifyDataSetChanged()

        if (answerDialog == null) {
            showAnswerDialog()
        }
    }

    private fun showAnswerDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_answer, null)
        val recyclerView = dialogView.findViewById<RecyclerView>(R.id.recyclerView_answer)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = answerListAdapter

        val builder = AlertDialog.Builder(this)
        builder.setView(dialogView)
        builder.setPositiveButton("确定") { dialog, _ ->
            dialog.dismiss()
        }

        answerDialog = builder.create()
        answerDialog?.show()
    }

    private fun addSignInMessage(signInMessage: String) {
        signInMessages.add(signInMessage)
        signInListAdapter.notifyDataSetChanged()

        if (signInDialog == null) {
            showSignInDialog()
        }
    }

    private fun showSignInDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_sign_in, null)
        val recyclerView = dialogView.findViewById<RecyclerView>(R.id.recyclerView_sign_in)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = signInListAdapter

        val builder = AlertDialog.Builder(this)
        builder.setView(dialogView)
        builder.setPositiveButton("结束签到") { dialog, _ ->
            dialog.dismiss()
        }

        signInDialog = builder.create()
        signInDialog?.show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == SYSTEM_ALERT_WINDOW_PERMISSION_CODE) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "需要 SYSTEM_ALERT_WINDOW 权限来显示悬浮窗", Toast.LENGTH_SHORT).show()
            }
        }
    }


    private fun initializePlayer() {
        val renderersFactory = DefaultRenderersFactory(this).apply {
            setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER)
        }

        player = ExoPlayer.Builder(this, renderersFactory).build().also { exoPlayer ->
            playerView.player = exoPlayer

            // 设置视频路径
            val videoPath = "rtmp://8.130.33.78:1935/compressed_stream/$classId"
            val mediaItem = MediaItem.fromUri(Uri.parse(videoPath))

            // 准备播放器
            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.prepare()
            exoPlayer.play()

            // 添加监听器
            exoPlayer.addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    handlePlayerError(error)
                }
            })
        }
    }

    private fun handlePlayerError(error: PlaybackException) {
        // 显示错误信息
        // 这里可以根据需要显示Toast或Log

        // 延迟一段时间后重新初始化播放器
        GlobalScope.launch(Dispatchers.Main) {
            delay(retryDelayMillis)
            player?.release()  // 释放当前播放器
            initializePlayer()  // 重新初始化播放器
        }
    }

    override fun onExitClicked() {
        finish()
    }

    override fun onEndClassClicked() {
            val endclassMessage = """{
            "type": "CLASS_END",
            "sender": "$realName"
        }"""
        webSocketClient.sendMessage(endclassMessage)
    }

    override fun onDestroy() {
        super.onDestroy()
        webSocketClient.close()
    }
}