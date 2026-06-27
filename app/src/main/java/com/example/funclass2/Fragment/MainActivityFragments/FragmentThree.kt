package com.example.funclass2.Fragment.MainActivityFragments

import android.content.Context.INPUT_METHOD_SERVICE
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import androidx.core.content.ContextCompat.getSystemService
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.funclass2.RecycleViewAdapter.AILeftAdapter
import com.example.funclass2.RecycleViewAdapter.AIRightAdapter
import com.example.funclass2.databinding.FragmentThreeBinding
import com.example.funclass2.pojo.AiChat
import com.example.funclass2.pojo.AiChatData
import com.example.funclass2.qianfan.QianfanModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch



class FragmentThree : Fragment() {

    private lateinit var binding: FragmentThreeBinding
    private var leftItemList = ArrayList<AiChatData>()
    private lateinit var aiLeftAdapter: AILeftAdapter
    private lateinit var aiRightAdapter: AIRightAdapter
    private var qianfanModel = QianfanModel()
    private val TAG = "---"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentThreeBinding.inflate(inflater, container, false)
        init()
        //点击增加对话
        addClick()
        //点击发送
        sendClick()
        //适配器初始化
        adapterInit()
        //检测输入框中是否有内容
        check()

        binding.rightRecyclerView.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                binding.inputText.clearFocus()
                binding.root.post {
                    val imm = requireActivity().getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.hideSoftInputFromWindow(binding.inputText.windowToken, 0)
                }
            }
            false
        }

        // 监听数据变化，并在数据变化后滑动到底部
        aiRightAdapter.registerAdapterDataObserver(object : RecyclerView.AdapterDataObserver() {
            override fun onChanged() {
                super.onChanged()
//                binding.rightRecyclerView.scrollToPosition(aiRightAdapter.itemCount - 1)
                // 或者使用 smoothScrollToPosition() 平滑滚动到最后一个位置
                binding.rightRecyclerView.smoothScrollToPosition(aiRightAdapter.itemCount - 1)
            }
        })

        return binding.root
    }

    private fun init() {
        leftItemList.clear()
        listAdd()
    }

    private fun listAdd() {
        var aiChat = AiChat(null, 0, "这里是趣学AI，我会尝试帮您解答任何问题。")
        var list = ArrayList<AiChat>()
        list.add(aiChat)
        var aiChatData = AiChatData(null, null, "这是一段对话", list)
        leftItemList.add(aiChatData)
    }

    private fun adapterInit() {
        //left适配器
        aiLeftAdapter = AILeftAdapter(
            leftItemList,
            object : AILeftAdapter.LeftClickInterface {
                override fun leftClickMethod(aiChatList: ArrayList<AiChat>) {
                    aiRightAdapter.changeList(aiChatList)
                }
            }
        )
        binding.leftRecyclerView.adapter = aiLeftAdapter
        binding.leftRecyclerView.layoutManager = LinearLayoutManager(binding.root.context)

        //right适配器
        aiRightAdapter = AIRightAdapter(leftItemList.get(0).aiChatList)
        binding.rightRecyclerView.adapter = aiRightAdapter
        binding.rightRecyclerView.layoutManager = LinearLayoutManager(binding.root.context)
    }

    //点击增加对话
    private fun addClick() {
        binding.addCard.setOnClickListener {
            leftItemList = aiLeftAdapter.getList()
            listAdd()
            aiLeftAdapter.changeList(leftItemList)
        }
    }

    //点击发送
    private fun sendClick() {
        binding.send.setOnClickListener {
            val userMessage = binding.inputText.text.toString().trim()
            if (userMessage.isNotEmpty()) {
                binding.inputText.setText("")
                lifecycleScope.launch {
                    val userAiChat = AiChat(null, 1, userMessage)
                    val aiChatList = aiRightAdapter.getList()
                    aiChatList.add(userAiChat)
                    val aiAiChat = AiChat(null, 0, "请稍等...")
                    aiChatList.add(aiAiChat)
                    // 切换回主线程更新 UI
                    //更新我的对话
                    withContext(Dispatchers.Main) {
                        aiRightAdapter.changeList(aiChatList)
                    }
                    // 耗时操作放在后台线程中执行
                    val aiMessage = withContext(Dispatchers.IO) {
                        qianfanModel.main(userMessage)
                    }
                    aiAiChat.text = aiMessage
                    // 切换回主线程更新 UI
                    //更新ai的对话
                    withContext(Dispatchers.Main) {
                        aiRightAdapter.changeList(aiChatList)
                    }
                }
            }
        }

    }

    //检测输入框中是否有内容
    private fun check() {

        binding.inputText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // 文本变化之前
                Log.e(TAG, "beforeTextChanged: ", )
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // 文本变化过程中
                Log.e(TAG, "onTextChanged: ", )
            }

            override fun afterTextChanged(s: Editable?) {
                Log.e(TAG, "afterTextChanged: ", )
                // 文本变化之后
                val text = s.toString()
                if (text.isNotEmpty()) {
                    binding.send.alpha = 1F
                } else {
                    binding.send.alpha = 0.5F
                }
            }
        })
    }
}