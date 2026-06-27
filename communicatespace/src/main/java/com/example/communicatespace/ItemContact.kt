package com.example.communicatespace

data class ItemContact(
    var headimg:String,
    val username:String,
    val title:String,
    val type: String,
    val content: String,
    val imgs:List<String>,
    val releaseTime: String,
    val likeNum: Int,
)
