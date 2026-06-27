package com.example.teachertestwork.pojo

class QuestionInfo(
    var question_title:String?,
    var question_img:Int?,
    var question_chooses:MutableList<String>?,
    var question_answer:String?,
    var question_type:Int
)
class QuestionInfoo(
    var question_title:String?,
    var question_img:Int?,
    var question_chooses:MutableList<String>?,
    var question_answer:String?,
    var question_type:Int,
    var isSelected: Boolean = false // 添加选中状态
)