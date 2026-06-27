package com.example.group.response

data class ClassInfoResponse (
    val code: Int,
    val message: String,
    val data: List<ClassInfo>
)

data class ClassInfo (
    val classId:Int?,
    val className:String?,
    val subject:String?,
    val teacherId:Int?,
    val classPlace:String?,
    val classWeek:String?,
    val startLesson:Int?,
    val span:Int?,
    val weekday:Int?
)