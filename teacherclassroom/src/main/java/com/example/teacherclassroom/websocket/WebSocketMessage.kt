package com.example.teacherclassroom.websocket
data class WebSocketMessage(
    val type : String?,
    val sender: String,
    val content: String,
    val uuid: String?,
    val answer :String?,
    val options: List<String>
)
