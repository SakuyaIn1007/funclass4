package com.example.groupchat

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.groupchat.pojo.ClassInfo

class SharedViewModel : ViewModel() {
    private val _classInfoList = MutableLiveData<List<ClassInfo>>()
    val classInfoList: LiveData<List<ClassInfo>> get() = _classInfoList

    private val _selectedGroupId = MutableLiveData<String>()
    val selectedGroupId: LiveData<String> get() = _selectedGroupId

    private val _messages = MutableLiveData<MutableMap<String, MutableList<Message>>>()
    val messages: LiveData<MutableMap<String, MutableList<Message>>> get() = _messages

    init {
        _messages.value = mutableMapOf()
    }

    fun setClassInfoList(classInfoList: List<ClassInfo>) {
        _classInfoList.value = classInfoList
    }

    fun setSelectedGroupId(groupId: String) {
        _selectedGroupId.value = groupId
    }

    fun addMessage(groupId: String, message: Message) {
        val messagesMap = _messages.value ?: mutableMapOf()
        val groupMessages = messagesMap[groupId] ?: mutableListOf()
        groupMessages.add(message)
        messagesMap[groupId] = groupMessages
        _messages.value = messagesMap
    }
}
