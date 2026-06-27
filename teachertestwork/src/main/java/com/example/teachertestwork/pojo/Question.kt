package com.example.teachertestwork.pojo

data class Question(
    val questionContent: String,
    val options: List<String>,
    val studentAnswer: String,
    val questionImageRes: Int? = null // 新增的可选字段，用于存储图片资源ID
)
