package org.jxxy.debug.Entity

import java.util.Date

data class Notice(
    val noticeId: Int,
    val noticeType: String,
    val noticeTitle: String,
    val message: String,
    val startTime: Date,
    val teacherName: String
)

data class NoticeResponse(
    val code: Int,
    val message: String,
    val data: Data
)

data class Data(
    val notices: List<Notice>
)