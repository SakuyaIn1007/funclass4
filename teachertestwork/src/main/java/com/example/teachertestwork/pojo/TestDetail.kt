package com.example.teachertestwork.pojo

data class TestDetail(
    val studentId: Int,
    val testId: Int,
    val studentAnswer: String,
    val grade: Int?,
    val accomplish: Int,
    val username: String
)
