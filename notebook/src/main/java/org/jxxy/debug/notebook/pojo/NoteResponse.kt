package org.jxxy.debug.notebook.pojo

import org.jxxy.debug.notebook.pojo.Note
import java.time.OffsetDateTime

data class NoteResponse(
    val code: Int,
    val message: String,
    val data: List<Note>
)
