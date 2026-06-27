package com.example.communicatespace.pojo

import java.util.Date

class CommentResponse(
    val code:Int,
    val message:String,
    val data:DiscussData
)
class SendCommentInfo(
    val userName: String?,
    val message: String
)
class DiscussData(
    val discusses:List<CommentData>
)
class CommentData(
    val discussId:Int,
    val communicateId:Int,
    val userId:Int,
    val message:String,
    val releaseTime:String,
    val username: String,
    val realName:String
)
// 定义数据类
data class SendCommentRequest(
    var communicationId: Int,
    var message: String,
    val releaseTime: Date
)