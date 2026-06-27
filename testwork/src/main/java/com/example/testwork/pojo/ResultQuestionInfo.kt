package com.example.testwork.pojo

class ResultQuestionInfo(
    val question:String,
    val questionImg:Int?,
    val type:Int,
    val chooses:MutableList<String>?,
    val answerImg:Int?,
    val answerText:String?,
    val questionAnswer:String
)