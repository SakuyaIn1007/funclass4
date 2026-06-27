package com.example.thelesson.fragment

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.thelesson.R
import com.example.thelesson.adapter.Comment
import com.example.thelesson.adapter.CommunicateAdapter
import com.example.thelesson.databinding.FragmentCommentBinding
import com.example.thelesson.defItems.MyButton
import com.example.thelesson.defItems.WebSocketClient
import com.example.thelesson.defItems.WebSocketMessage
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException

class CommunicateFragment : Fragment() {
    private var _binding:FragmentCommentBinding?=null
    private val binding get() = _binding!!
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CommunicateAdapter
    private lateinit var send: ImageView
    private lateinit var webSocketClient:WebSocketClient
    private val comments = mutableListOf<Comment>()
    private var classId=0
    private var realName:String?=null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding= FragmentCommentBinding.inflate(inflater,container,false)
        classId = requireActivity().intent.getIntExtra("classId", -1)
        val classroomPreferences = requireActivity().getSharedPreferences("classroom_prefs", Context.MODE_PRIVATE)
        realName = classroomPreferences.getString("realName", null) // 初始化 realName
        Log.d("sdh", "RealName in onCreate: $realName")
        val wsUrl = "ws://47.121.185.247:8888/websocket/classroom/$classId"
        webSocketClient = WebSocketClient(wsUrl)

        webSocketClient.setOnMessageReceivedListener { message ->
            requireActivity().runOnUiThread {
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
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 初始化RecyclerView
        recyclerView = binding.recyclerView
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // 初始化Adapter
        adapter = CommunicateAdapter(comments)
        recyclerView.adapter = adapter

        // 添加一些示例数据
        addSampleComments()
    }
    private fun handleIncomingMessage(message: String) {
        val gson = Gson()
        try {
            val commentMessage = gson.fromJson(message, WebSocketMessage::class.java)
            if (commentMessage.type == "CLASS_COMMENT") {
                val comment = Comment(commentMessage.sender, commentMessage.content)
                adapter.addComment(comment)
                recyclerView.scrollToPosition(adapter.itemCount - 1)
            }
        } catch (e: JsonSyntaxException) {
            Log.e("WebSocket", "JSON 解析错误: ${e.message}")
        }
    }

    private fun addSampleComments() {
        comments.add(Comment("学生A", "举手\uD83D\uDE4B"))
        comments.add(Comment("学生B", "给老师点了一个赞\uD83D\uDC4D"))
        comments.add(Comment("学生C", "这个问题好难啊"))
        adapter.notifyDataSetChanged()
    }

    fun addComment(comment: Comment) {
        adapter.addComment(comment)
        recyclerView.scrollToPosition(adapter.itemCount - 1)
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        webSocketClient.close()
    }
}
