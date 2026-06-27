package com.example.funclass2.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.funclass2.R
import com.example.funclass2.data.local.PreferencesManager
import com.example.funclass2.data.repository.ClassRepository
import com.example.funclass2.pojo.AnalyseData
import com.example.funclass2.pojo.ClassInfo
import com.example.funclass2.pojo.LeaveMessageData
import com.example.funclass2.pojo.RankingInfo
import com.zhuangfei.timetable.model.Schedule
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.launch
import java.time.LocalDate

data class TeacherUiState(
    val scheduleList: ArrayList<Schedule> = ArrayList(),
    val myClassList: ArrayList<ClassInfo> = ArrayList(),
    val leaveMessages: List<LeaveMessageData> = emptyList(),
    val analyseDataList: List<AnalyseData> = emptyList(),
    val rankingList: List<RankingInfo> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class TeacherViewModel(
    private val prefs: PreferencesManager,
    private val classRepository: ClassRepository = ClassRepository(prefs)
) : ViewModel() {

    private val _uiState = MutableLiveData(TeacherUiState())
    val uiState: LiveData<TeacherUiState> = _uiState

    private val gson = Gson()

    init {
        loadHardcodedData()
        loadTimetable()
    }

    private fun loadHardcodedData() {
        val leaveMessages = listOf(
            LeaveMessageData(
                "https://oss-bucket-debug.oss-cn-hangzhou.aliyuncs.com/img/b.png",
                "井一",
                "请假一天么么哒"
            ),
            LeaveMessageData(
                "https://oss-bucket-debug.oss-cn-hangzhou.aliyuncs.com/-18291127e97af802.jpg",
                "井一",
                "我因突发性健康问题原因，需要进行休息和调整，特此向老师请假，望批准"
            ),
            LeaveMessageData(
                "https://oss-bucket-debug.oss-cn-hangzhou.aliyuncs.com/img/c.png",
                "井一",
                "这样的请假通知明确表达了健康问题为由的请假原因，同时显示了你对工作/学习的责任感和对恢复健康的积极态度，有助于老师理解和批准你的请假申请。"
            )
        )

        val analyseDataList = listOf(
            AnalyseData("第1小题", 18, 24),
            AnalyseData("第2小题", 17, 24),
            AnalyseData("第3小题", 20, 24),
            AnalyseData("第4小题", 10, 24),
            AnalyseData("第5小题", 21, 24),
            AnalyseData("第6小题", 14, 24),
            AnalyseData("第7小题", 4, 24),
            AnalyseData("第8小题", 6, 24),
            AnalyseData("第9小题", 23, 24)
        )

        val rankingList = listOf(
            RankingInfo("1", R.drawable.student, "张同学"),
            RankingInfo("2", R.drawable.student_green, "王同学"),
            RankingInfo("3", R.drawable.student_pink, "李同学"),
            RankingInfo("4", R.drawable.student_yellow, "赵同学"),
            RankingInfo("5", R.drawable.student, "邬同学"),
            RankingInfo("6", R.drawable.student_gray, "梁同学"),
            RankingInfo("7", R.drawable.student_pink, "陈同学"),
            RankingInfo("8", R.drawable.student_green, "吴同学"),
            RankingInfo("9", R.drawable.student_yellow, "夏同学"),
            RankingInfo("10", R.drawable.student_gray, "刘同学"),
            RankingInfo("11", R.drawable.student, "史同学"),
            RankingInfo("12", R.drawable.student_pink, "许同学"),
            RankingInfo("13", R.drawable.student_green, "钱同学"),
            RankingInfo("14", R.drawable.student_yellow, "胡同学"),
            RankingInfo("15", R.drawable.student, "马同学")
        )

        _uiState.value = _uiState.value?.copy(
            leaveMessages = leaveMessages,
            analyseDataList = analyseDataList,
            rankingList = rankingList
        )
    }

    fun loadTimetable() {
        _uiState.value = _uiState.value?.copy(isLoading = true)
        viewModelScope.launch {
            val result = classRepository.getTimetable()
            result.fold(
                onSuccess = { classes ->
                    val today = LocalDate.now()
                    val dayOfWeekNumber = today.dayOfWeek.value

                    val scheduleList = ArrayList<Schedule>()
                    val myClassList = ArrayList<ClassInfo>()

                    for (css in classes) {
                        val type = object : TypeToken<List<Int>>() {}.type
                        val list: List<Int> = gson.fromJson(css.classWeek, type)
                        val newList = listOf(*list.toTypedArray())

                        scheduleList.add(
                            Schedule(
                                css.className, css.classPlace, css.teacherId.toString(),
                                newList, css.startLesson, css.span, css.weekday, 1
                            )
                        )

                        if (css.weekday == dayOfWeekNumber) {
                            myClassList.add(ClassInfo(css.className, "1", css.classId))
                        }
                    }

                    _uiState.value = _uiState.value?.copy(
                        scheduleList = scheduleList,
                        myClassList = myClassList,
                        isLoading = false
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value?.copy(
                        isLoading = false,
                        errorMessage = e.message
                    )
                }
            )
        }
    }
}
