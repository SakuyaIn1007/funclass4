package com.example.thelesson.fragment

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.bookresources.BookResourcesActivity
import com.example.thelesson.R
import com.example.thelesson.adapter.AnswerListAdapter
import com.example.thelesson.adapter.Comment
import com.example.thelesson.adapter.SignInListAdapter
import com.example.thelesson.databinding.FragmentTeachBinding
import com.example.thelesson.defItems.CheckInPopupWindow
import com.example.thelesson.defItems.QuizPopupWindow
import com.example.thelesson.defItems.WebSocketClient
import com.example.thelesson.defItems.WebSocketMessage
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import kotlin.math.sign

class MainTeachFragment: Fragment() {
    private var _binding:FragmentTeachBinding?=null
    private val binding get() = _binding!!
    private lateinit var webSocketClient:WebSocketClient
    private lateinit var gameBtn:CardView
    private lateinit var pollBtn:CardView
    private lateinit var signBtn:CardView
    private lateinit var interactiveBtn:CardView
    private lateinit var workBtn:CardView
    private lateinit var bookBtn:CardView
    private var answerMessages: MutableList<Pair<String, Boolean>> = mutableListOf()
    private lateinit var answerListAdapter: AnswerListAdapter
    private var answerDialog: AlertDialog? = null
    private var signInMessages: MutableList<String> = mutableListOf()
    private lateinit var signInListAdapter: SignInListAdapter
    private var signInDialog: AlertDialog? = null
    private var classId=0
    private var realName:String?=null
    private lateinit var quizAnswer: String


    private lateinit var draggablePopupWindow: QuizPopupWindow
    private lateinit var checkInPopupWindow: CheckInPopupWindow
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding= FragmentTeachBinding.inflate(inflater,container,false)
        init()
        val classroomPreferences = requireActivity().getSharedPreferences("classroom_prefs", Context.MODE_PRIVATE)
        realName = classroomPreferences.getString("realName", null) // 初始化 realName
        Log.d("sdh", "RealName in onCreate: $realName")
        // 初始化 WebSocket 客户端
        val wsUrl = "ws://47.121.185.247:8888/websocket/classroom/$classId"
        signInListAdapter = SignInListAdapter(signInMessages)
        answerListAdapter = AnswerListAdapter(answerMessages)
        webSocketClient = WebSocketClient(wsUrl)
        webSocketClient.setOnMessageReceivedListener { message ->
            requireActivity().runOnUiThread {
                handleIncomingMessage(message)
            }
        }
        return binding.root
    }
    private fun init(){
        gameBtn=binding.gameCard
        pollBtn=binding.pollsCard
        signBtn=binding.SignInCard
        interactiveBtn=binding.interactiveCard
        workBtn=binding.homeworkCard
        bookBtn=binding.bookCard
        //
//        draggablePopupWindow = QuizPopupWindow(requireContext())
//        draggablePopupWindow.setOnPostQuizListener(object :QuizPopupWindow.OnPostQuizListener{
//            override fun OnPostQuiz(QuizContent:String?,QuizAnswer:String,option1: String?,option2: String?,option3: String?,option4: String?){
//                   PostQuizToStudent(QuizContent,QuizAnswer,option1,option2,option3,option4)
//            }
//        })
        //
//        checkInPopupWindow = CheckInPopupWindow(requireContext())
//        checkInPopupWindow.setOnCheckInSubmitListener(object : CheckInPopupWindow.OnCheckInPostListener {
//            override fun onCheckInPost() {
//                Toast.makeText(requireContext(), "Check-in Submitted", Toast.LENGTH_SHORT).show()
//                val checkInPostMessage = """{
//                "type": "SIGN_IN_REQUEST",
//                "sender": "$realName",
//                "content": "发起了签到"
//                 }"""
//                webSocketClient.sendMessage(checkInPostMessage)
//            }
//        })
        //
        gameBtn.setOnClickListener {

        }
        pollBtn.setOnClickListener {

        }
        signBtn.setOnClickListener {
//            checkInPopupWindow.show()

            // 创建对话框的布局
            val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_postsignin, null)

            // 使用 AlertDialog.Builder 创建对话框
            val dialogBuilder = AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setTitle("请输入签到码")
                .setPositiveButton("发布签到") { dialog, _ ->
                    // 获取输入框的内容
                    val digit1 = dialogView.findViewById<EditText>(R.id.et_digit1).text.toString()
                    val digit2 = dialogView.findViewById<EditText>(R.id.et_digit2).text.toString()
                    val digit3 = dialogView.findViewById<EditText>(R.id.et_digit3).text.toString()
                    val digit4 = dialogView.findViewById<EditText>(R.id.et_digit4).text.toString()
                    val allDigits = digit1 + digit2 + digit3 + digit4

                    // 处理所有输入的数字
                    // TODO: 添加处理逻辑
                    val checkInPostMessage = """{
                        "type": "SIGN_IN_REQUEST",
                        "sender": "$realName",
                        "content": "发起了签到"
                        }"""
                    webSocketClient.sendMessage(checkInPostMessage)

                    dialog.dismiss()

                    showSignInDialog()
                }
                .setNegativeButton("取消") { dialog, _ ->
                    dialog.dismiss()
                }

            // 创建并显示对话框
            val dialog = dialogBuilder.create()
            dialog.show()

            // 设置输入框的 TextWatcher
            setupTextWatchers(dialogView)

        }
        interactiveBtn.setOnClickListener {

        }
        workBtn.setOnClickListener {
            draggablePopupWindow.show()
        }
        bookBtn.setOnClickListener {
            val intent = Intent(binding.root.context, BookResourcesActivity::class.java)
            binding.root.context.startActivity(intent)
        }
        binding.cardF1.setOnClickListener {

        }
        binding.cardF2.setOnClickListener {

        }
        binding.cardF3.setOnClickListener {

        }
        binding.card4.setOnClickListener {

        }
        binding.cardF5.setOnClickListener {

        }
        binding.cardF6.setOnClickListener {

        }
        binding.cardF7.setOnClickListener {

        }
    }

    private fun setupTextWatchers(dialogView: View) {
        val etDigit1 = dialogView.findViewById<EditText>(R.id.et_digit1)
        val etDigit2 = dialogView.findViewById<EditText>(R.id.et_digit2)
        val etDigit3 = dialogView.findViewById<EditText>(R.id.et_digit3)
        val etDigit4 = dialogView.findViewById<EditText>(R.id.et_digit4)

        etDigit1.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                if (s.length == 1) etDigit2.requestFocus()
            }
            override fun afterTextChanged(s: Editable) {}
        })

        etDigit2.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                if (s.length == 1) etDigit3.requestFocus()
            }
            override fun afterTextChanged(s: Editable) {}
        })

        etDigit3.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                if (s.length == 1) etDigit4.requestFocus()
            }
            override fun afterTextChanged(s: Editable) {}
        })

        etDigit4.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable) {}
        })
    }


    private fun handleIncomingMessage(message: String) {
        val gson = Gson()
        try {
            val commentMessage = gson.fromJson(message, WebSocketMessage::class.java)
             if (commentMessage.type == "SIGN_IN") {
                val signInMessage = commentMessage.sender + ":已签到"
//                setCheckInContent("开始签到", signInMessage)
                addSignInMessage(signInMessage)
            }
//             else if (commentMessage.type == "ANSWER") {
//                Log.d("anssss", "handleIncomingMessage: q$quizAnswer    c${commentMessage.content}")
//
//                val isCorrect = quizAnswer == commentMessage.content
//                val resultMessage = Pair(commentMessage.sender, isCorrect)
//                addAnswerMessage(resultMessage)
//            }
        }
        catch (e: JsonSyntaxException) {
            Log.e("WebSocket", "JSON 解析错误: ${e.message}")
        }
    }

//    fun setCheckInContent(CheckInStudentName: String, checkInText: String) {
//        checkInPopupWindow.setCheckInContent(CheckInStudentName, checkInText)
//    }
//    fun PostQuizToStudent(QuizContent:String?,QuizAnswer:String,option1: String?,option2: String?,option3: String?,option4: String?){
//        quizAnswer=QuizAnswer
//        Log.d("posttostudnet", "$QuizContent $QuizAnswer $option1 $option2 $option3 $option4")
//        val message = """{
//            "type": "QUESTION_MULTIPLE_CHOICE",
//            "sender": "$realName",
//            "content": "$QuizContent",
//            "options": ["$option1","$option2","$option3","$option4"],
//            "answer": "$QuizAnswer"
//        }"""
//        webSocketClient.sendMessage(message)
//    }
//    private fun addAnswerMessage(answerMessage: Pair<String, Boolean>) {
//        answerMessages.add(answerMessage)
//        answerListAdapter.notifyDataSetChanged()
//
//        if (answerDialog == null) {
//            showAnswerDialog()
//        }
//    }

//    private fun showAnswerDialog() {
//        val dialogView = layoutInflater.inflate(R.layout.dialog_answer, null)
//        val recyclerView = dialogView.findViewById<RecyclerView>(R.id.recyclerView_answer)
//        recyclerView.layoutManager = LinearLayoutManager(requireContext())
//        recyclerView.adapter = answerListAdapter
//
//        val builder = AlertDialog.Builder(requireContext())
//        builder.setView(dialogView)
//        builder.setPositiveButton("确定") { dialog, _ ->
//            dialog.dismiss()
//        }
//
//        answerDialog = builder.create()
//        answerDialog?.show()
//    }
//
    private fun addSignInMessage(signInMessage: String) {
        signInMessages.add(signInMessage)
        signInListAdapter.notifyDataSetChanged()

//        if (signInDialog == null) {
//            showSignInDialog()
//        }
    }

    private fun showSignInDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_sign_in, null)
        val recyclerView = dialogView.findViewById<RecyclerView>(R.id.recyclerView_sign_in)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = signInListAdapter

        val builder = AlertDialog.Builder(requireContext())
        builder.setView(dialogView)
        builder.setPositiveButton("结束签到") { dialog, _ ->
            dialog.dismiss()
        }

        signInDialog = builder.create()
        signInDialog?.show()
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding=null
        webSocketClient.close()
    }
}
