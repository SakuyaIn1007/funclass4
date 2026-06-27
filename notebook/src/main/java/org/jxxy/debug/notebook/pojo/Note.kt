package org.jxxy.debug.notebook.pojo

data class Note(
    val noteId: Int,
    val userId: Int,
    val noteName: String,
    val ossFileName: String,
    val noteUrl: String,
    val updateTime: String
)
