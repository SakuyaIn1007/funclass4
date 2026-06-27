package com.example.communicatespace.pojo

import android.service.autofill.UserData

data class LoadResponse(
    val code: Int,
    val message: String,
    val data: UserData?
)