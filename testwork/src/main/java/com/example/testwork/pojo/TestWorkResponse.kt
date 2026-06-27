package com.example.testwork.pojo

data class TestWorkResponse(
    val code: Int,
    val message: String,
    val data: List<TestWork>
)