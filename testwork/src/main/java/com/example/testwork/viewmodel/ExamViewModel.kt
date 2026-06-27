package com.example.testwork.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.testwork.pojo.QuestionFormatted
import com.example.testwork.pojo.QuestionsResponse
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jxxy.debug.common.base.BaseViewModel
import org.jxxy.debug.common.data.PreferencesManager
import java.io.IOException

class ExamViewModel(private val prefs: PreferencesManager) : BaseViewModel() {

    private val _questions = MutableLiveData<List<QuestionFormatted>>()
    val questions: LiveData<List<QuestionFormatted>> = _questions

    private val _toastMessage = MutableLiveData<String>()
    val toastMessage: LiveData<String> = _toastMessage

    private val imgList = mutableListOf(
        com.example.testwork.R.drawable.question_img1,
        com.example.testwork.R.drawable.question_img2,
        com.example.testwork.R.drawable.question_img3,
        com.example.testwork.R.drawable.question_img4,
        com.example.testwork.R.drawable.question_img5,
    )

    fun loadQuestions(testId: Int) {
        launchOnIO {
            val client = OkHttpClient()
            val url = HttpUrl.Builder()
                .scheme("http")
                .host("47.121.185.247")
                .port(8888)
                .addEncodedPathSegment("question")
                .addEncodedPathSegment("getQuestionsByTestId")
                .addQueryParameter("tid", testId.toString())
                .build()

            val request = Request.Builder().url(url).build()

            try {
                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val resBody = response.body?.string()
                    val gson = Gson()
                    val responseObj = gson.fromJson(resBody, QuestionsResponse::class.java)
                    if (responseObj.code == 200) {
                        val questions = responseObj.data
                        val listType = object : TypeToken<List<String>>() {}.type
                        var count = 0
                        val questionList = ArrayList<QuestionFormatted>()
                        for (question in questions) {
                            val chooses: List<String> =
                                gson.fromJson(question.chooses, listType)
                            val answers: List<String> =
                                gson.fromJson(question.answers, listType)
                            questionList.add(
                                QuestionFormatted(
                                    question.questionId,
                                    question.courseType,
                                    question.showType,
                                    question.content,
                                    chooses,
                                    answers,
                                    question.publishTeacherId,
                                    imgList[count++]
                                )
                            )
                        }
                        _questions.postValue(questionList)
                    }
                }
            } catch (e: IOException) {
                _toastMessage.postValue("获取题目失败，请稍后重试")
            }
        }
    }
}
