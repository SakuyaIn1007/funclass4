package com.example.group.response

data class GroupInfoResponse(
    val code: Int,
    val message: String,
    val data: GroupInfoData
)
data class GroupInfoData(
    val groupInfo:GroupInfo
)

data class GroupInfo(
    val teacherId: String,
    val teacherName: String,
    val teacherImg: String,
    val classes: ClassInfo,
    val studentGroupInfos: ArrayList<StudentGroupInfo>
)

data class StudentGroupInfo(
    val studentId: Int,
    val studentName: String,
    val studentImg: String,
    var groupId: Int
)