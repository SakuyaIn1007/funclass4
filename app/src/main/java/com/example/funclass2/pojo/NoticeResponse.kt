package com.example.funclass2.pojo

data class NoticesResponse(
    val code: Int,
    val message: String,
    val data: DataObject  // 注意这里的 data 对象应该正确映射到 JSON 结构中的 data 字段
)

data class DataObject(
    val notices: List<Notice>
)

data class Notice(
    val noticeId: Int,
    val noticeType: String,
    val noticeTitle: String,
    val message: String,
    val startTime: String,
    val teacherName: String
)
