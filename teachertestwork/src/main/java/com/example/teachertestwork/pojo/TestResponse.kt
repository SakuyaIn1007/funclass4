package com.example.teachertestwork.pojo

data class TestResponse(
    val code: Int,
    val message: String,
    val data: List<TestDetail>
)
