package com.example.funclass2.pojo

import java.util.Date

data class TestWorkResponse (
    val code: Int,
    val message: String,
    val data: List<TestWork>
)

data class TestWork(
    val testId: Int?,
    val testTitle: String?,
    val testType: Int?,
    val questionIds: String?,
    val joinClasses: String?,
    val startTime: Date?,
    val endTime: Date?,
    val publishTeacherId: Int?
)