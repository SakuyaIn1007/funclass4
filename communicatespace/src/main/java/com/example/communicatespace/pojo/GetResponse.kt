package com.example.communicatespace.pojo

import android.service.autofill.UserData
import java.util.Date

data class GetResponse (
    val code: Int,
    val message: String,
    val data: List<SpaceInfo>
)
data class TalkData(
    val spaceInfo: SpaceInfo
)
data class SpaceInfo(
    val headimg:String,
    val username:String,
    val communicationId:Int,
    val userId:Int,
    val title:String,
    val type: String,
    val content: String,
    val imgs:String,
    val releaseTime: String,
    val like_wennum: Int,
    val realName:String
   // val communicateInfoList:ArrayList<CommunicateInfo>
)
data class CommunicateInfo (
    var title:String,
    var type:String,
    var content:String,
    var releaseTime: Date
)