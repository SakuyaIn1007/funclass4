package org.jxxy.debug.Entity

import java.util.Date
class LoadInformationResponse(
    val code:Int,
    val message: String,
    val data: LoadInformationData
)
class LoadInformationData (
    var noticeType:Int,
    var noticeTitle:String,
    var message:String,
    val startTime:Date,
    val classes:MutableList<String>,
    var teacherId:Int
)
data class ClassInfoResponse(
    val code: Int,
    val message: String,
    val data:List<ClassInfoData>
)
data class ClassInfoData(
    val classId: Int,
    val className: String,
    val subject: String,
    val teacherId: Int,
    val classPlace: String,
    val classWeek: String,
    val startLesson: Int,
    val span: Int,
    val weekday: Int
)