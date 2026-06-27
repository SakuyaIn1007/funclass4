package com.example.funclass2.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.funclass2.data.local.PreferencesManager
import com.example.funclass2.data.repository.ClassRepository
import com.example.funclass2.data.repository.HomeworkRepository
import com.example.funclass2.data.repository.NoticeRepository
import com.example.funclass2.pojo.Homework
import com.example.funclass2.pojo.Message
import com.zhuangfei.timetable.model.Schedule
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat




/*
* HomeViewModel.kt
* 职责说明
* 1. 负责首页课程表、通知、作业业务逻辑
* 2. 统一管理HomeUiState
* 3. 加载首页数据
* */
data class HomeUiState(
    val isLoading: Boolean = false,
    val homeworkList: List<Homework> = emptyList(),
    val messages: List<Message> = emptyList(),
    val scheduleList: List<Schedule> = emptyList(),
    val isLoggedIn: Boolean = false,
    val userId: Int = 0,
    val userRole: String = "",
    val errorMessage: String? = null
)

class HomeViewModel(
    private val prefs: PreferencesManager,
    private val classRepository: ClassRepository = ClassRepository(prefs),
    private val homeworkRepository: HomeworkRepository = HomeworkRepository(prefs),
    private val noticeRepository: NoticeRepository = NoticeRepository()
) : ViewModel() {

    private val _uiState = MutableLiveData(HomeUiState())
    val uiState: LiveData<HomeUiState> = _uiState

    private val gson = Gson()

    fun loadData() {
        _uiState.value = _uiState.value?.copy(
            isLoggedIn = prefs.isLoggedIn,
            userId = prefs.userId,
            userRole = prefs.userRole
        )

        loadTimetable()
        loadHomework()
        loadNotices()
    }

    private fun loadTimetable() {
        viewModelScope.launch {
            val result = classRepository.getTimetable()
            result.fold(
                onSuccess = { classes ->
                    val schedules = classes.map { css ->
                        val type = object : TypeToken<List<Int>>() {}.type
                        val list: List<Int> = gson.fromJson(css.classWeek, type)
                        val newList = listOf(*list.toTypedArray())
                        val schedule = Schedule(css.className, css.classPlace, css.teacherId.toString(), newList, css.startLesson, css.span, css.weekday, 1)
                        schedule.putExtras("classId", css.classId)
                        schedule
                    }

                    _uiState.value = _uiState.value?.copy(scheduleList = schedules)
                },
                onFailure = {
                    _uiState.value = _uiState.value?.copy(errorMessage = it.message)
                }
            )
        }
    }

    private fun loadHomework() {
        viewModelScope.launch {
            val result = homeworkRepository.getHomework()
            result.fold(
                onSuccess = { testWorks ->
                    val homeworkList = testWorks.map { testWork ->
                        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm")
                        val formattedStartTime = if (testWork.startTime != null) formatter.format(testWork.startTime) else ""
                        val formattedEndTime = if (testWork.endTime != null) formatter.format(testWork.endTime) else ""
                        Homework(testWork.testTitle, "", "", formattedStartTime, formattedEndTime)
                    }
                    _uiState.value = _uiState.value?.copy(homeworkList = homeworkList)
                },
                onFailure = { }
            )
        }
    }

    private fun loadNotices() {
        viewModelScope.launch {
            val result = noticeRepository.getNotices(prefs.userId)
            result.fold(
                onSuccess = { notices ->
                    val messages = notices.map { notice ->
                        Message(notice.noticeType, notice.message, notice.teacherName, notice.startTime)
                    }
                    _uiState.value = _uiState.value?.copy(messages = messages)
                },
                onFailure = { }
            )
        }
    }

    fun refresh() {
        loadData()
    }
}
