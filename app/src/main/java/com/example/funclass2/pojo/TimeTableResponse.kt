package com.example.funclass2.pojo

import java.util.Date

data class TimeTableResponse (
    val code: Int,
    val message: String,
    val data: List<Classes>
)

data class Classes(
    val classId: Int,
    val className: String?,
    val subject: String?,
    val teacherId: Integer?,
    val classPlace: String?,
    val classWeek: String?,
    val startLesson: Int,
    val span: Int,
    val weekday:Int
)