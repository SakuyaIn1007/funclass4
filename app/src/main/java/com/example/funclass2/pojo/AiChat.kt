package com.example.funclass2.pojo
class AiChatData(
    //表示对话Id
    var id: Int?,
    //表示用户Id
    var userId: Int?,
    //对话标题
    var chatTitle: String,
    var aiChatList: ArrayList<AiChat>
)
class AiChat(
    var chatId: Int?,
    //表示ai还是用户
    var roleId: Int,
    //消息
    var text: String
)

