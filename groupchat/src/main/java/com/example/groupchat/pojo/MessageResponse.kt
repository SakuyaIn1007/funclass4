package com.example.groupchat.pojo

import android.provider.ContactsContract.Data
import android.service.autofill.UserData
import java.util.Date
import javax.security.auth.Subject

class MessageResponse (
    val code: Int,
    val message: String,
    val data:Any?
)
class ClassResponse(
    val code:Int,
    val message: String,
    val data:List<ClassInfo>
)
class ClassInfo(
    val classId:Int,
    val className:String,
    val subject: String
)
class ChatsResponse(
    val code:Int,
    val message: String,
    val data:Chats
)
class Chats(
    val chats: List<MessageInfo>
)
class SendMessageInfo(
    var senderId:Int,
    var message: String,
    val time :Date,
    var groupId:String?
)
class WebSocketMessage(
    var senderId: Int,
    var realName: String?,
    var message: String?,
    var headImg:String?
)
class MessageInfo(
    var senderId:Int,
    var message: String,
    val time :Date,
    var groupId:String?,
    var username:String,
    var headImg:String,
    var realName:String
)