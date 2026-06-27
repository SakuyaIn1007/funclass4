package com.example.groupchat.Fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.groupchat.Adapter.MessageAdapter
import com.example.groupchat.Contact
import com.example.groupchat.Message
import com.example.groupchat.databinding.FragmentChatBinding
import com.example.groupchat.pojo.SendMessageInfo
import com.example.groupchat.pojo.WebSocketMessage
import com.example.groupchat.viewmodel.ChatViewModel
import org.jxxy.debug.common.data.BaseViewModelFactory
import org.jxxy.debug.common.data.PreferencesManager
import java.util.Date

class ChatFragment : Fragment() {
    private var _binding: FragmentChatBinding? = null
    private val binding get() = _binding!!
    private lateinit var recyclerViewMessages: RecyclerView
    private lateinit var messageAdapter: MessageAdapter
    private val thisMessages = mutableListOf<Message>()
    private var groupId: String? = null
    private var groupName: String? = null
    private lateinit var messageInfo: SendMessageInfo
    private var isDataLoaded = false
    private var senderId = 0
    private lateinit var chatViewModel: ChatViewModel
    private var isViewModelInitialized = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            groupId = it.getString(ARG_GROUP_ID)
            groupName = it.getString(ARG_GROUP_Name)
        }
        messageInfo = SendMessageInfo(0, "", Date(), groupId)

        val prefs = PreferencesManager(requireContext())
        val factory = BaseViewModelFactory(prefs)
        chatViewModel = ViewModelProvider(this, factory)[ChatViewModel::class.java]
        senderId = prefs.userId
        chatViewModel.init(groupId, senderId)
        isViewModelInitialized = true
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentChatBinding.inflate(inflater, container, false)
        recyclerViewMessages = binding.recyclerViewMessages
        recyclerViewMessages.layoutManager = LinearLayoutManager(context)
        messageAdapter = MessageAdapter(thisMessages)
        recyclerViewMessages.adapter = messageAdapter

        val btnSend = binding.btnSend
        val editTextMessage = binding.editTextMessage

        btnSend.setOnClickListener {
            val newMessage = editTextMessage.text.toString()
            if (newMessage.isNotBlank()) {
                val prefs = PreferencesManager(requireContext())
                val headImg = prefs.headimg.ifEmpty {
                    "https://gd-hbimg.huaban.com/e31c65d6e91f54ebc43af8cdf5bbbe27ea94d958452b-I06IS4_fw658"
                }
                val senderName = prefs.realName
                val message = Message(headImg, senderName, newMessage, true)
                thisMessages.add(message)
                messageInfo.message = newMessage
                messageInfo.senderId = senderId

                val webSocketMessage = WebSocketMessage(senderId, senderName, newMessage, headImg)
                chatViewModel.sendMessage(webSocketMessage)
                chatViewModel.saveMessage(messageInfo)

                messageAdapter.notifyItemInserted(thisMessages.size - 1)
                recyclerViewMessages.scrollToPosition(thisMessages.size - 1)
                editTextMessage.text.clear()
            }
        }

        binding.otherGroupchat.setOnClickListener {
            val activity = requireActivity() as com.example.groupchat.GroupChatActivity
            activity.showGroupMembers()
        }

        binding.groupchatGroupname.text = groupName
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (!isDataLoaded) {
            chatViewModel.getGroupChats()
            chatViewModel.connectWebSocket()
            isDataLoaded = true
        }

        chatViewModel.messages.observe(viewLifecycleOwner) { messageList ->
            thisMessages.clear()
            thisMessages.addAll(messageList)
            messageAdapter.notifyDataSetChanged()
            if (thisMessages.isNotEmpty()) {
                recyclerViewMessages.scrollToPosition(thisMessages.size - 1)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isViewModelInitialized) {
            chatViewModel.disconnectWebSocket()
        }
    }

    companion object {
        private const val ARG_GROUP_ID = "group_id"
        private const val ARG_GROUP_Name = "group_name"
        fun newInstance(groupId: Contact?) = ChatFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_GROUP_ID, groupId?.groupId.toString())
                putString(ARG_GROUP_Name, groupId?.name.toString())
            }
        }
    }
}
