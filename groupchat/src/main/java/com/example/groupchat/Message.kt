package com.example.groupchat

data class Message (
    val avatarUrl:String?,
    val senderName:String?,
    val tvMessage:String?,
    val isSentByUser: Boolean
)