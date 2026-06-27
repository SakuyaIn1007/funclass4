package com.example.funclass2.pojo

data class LoginResponse(
    val code: Int,
    val message: String,
    val data: UserData?
)
