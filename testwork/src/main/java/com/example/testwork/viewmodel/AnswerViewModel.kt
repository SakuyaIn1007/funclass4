package com.example.testwork.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.testwork.pojo.QuestionFormatted
import com.example.testwork.pojo.QuestionsResponse
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import org.jxxy.debug.common.base.BaseViewModel
import org.jxxy.debug.common.data.PreferencesManager
import java.io.IOException

class AnswerViewModel(private val prefs: PreferencesManager) : BaseViewModel() {

    private val _questions = MutableLiveData<List<QuestionFormatted>>()
    val questions: LiveData<List<QuestionFormatted>> = _questions

    private val _submitResult = MutableLiveData<SubmitResult>()
    val submitResult: LiveData<SubmitResult> = _submitResult

    private val _toastMessage = MutableLiveData<String>()
    val toastMessage: LiveData<String> = _toastMessage

    data class SubmitResult(
        val testId: Int,
        val correctAnswersCount: Int,
        val totalQuestionsCount: Int,
        val isCorrectList: List<Boolean>,
        val timeTaken: Long
    )

    private val imgList = mutableListOf(
        com.example.testwork.R.drawable.question_img3,
        com.example.testwork.R.drawable.question_img4,
        com.example.testwork.R.drawable.question_img5,
        null, null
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
                            var img: Int? = null
                            if (count < imgList.size - 1) {
                                img = imgList[count++]
                            }
                            questionList.add(
                                QuestionFormatted(
                                    question.questionId,
                                    question.courseType,
                                    question.showType,
                                    question.content,
                                    chooses,
                                    answers,
                                    question.publishTeacherId,
                                    img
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

    fun submitAnswers(
        testId: Int,
        userAnswers: List<List<Int>>,
        questionList: List<QuestionFormatted>,
        answeredSize: Int,
        timeTaken: Long
    ) {
        launchOnIO {
            var correctAnswersCount = 0
            val isCorrectList = mutableListOf<Boolean>()

            questionList.forEachIndexed { index, question ->
                isCorrectList.add(false)
                if (index < userAnswers.size) {
                    val correctAnswers = question.answers.map { it.toInt() }
                    val userAnswer = userAnswers[index]

                    if (userAnswer == correctAnswers) {
                        correctAnswersCount++
                        isCorrectList[index] = true
                    }
                }
            }

            val gson = Gson()
            val studentAnswerJson = gson.toJson(userAnswers)

            val jsonObject = mapOf(
                "studentId" to prefs.userId,
                "testId" to testId,
                "studentAnswer" to studentAnswerJson,
                "grade" to correctAnswersCount.toString(),
                "accomplish" to if (answeredSize == questionList.size) 1 else 3
            )

            val jsonRequestBody = gson.toJson(jsonObject)

            val requestBody = RequestBody.create(
                "application/json; charset=utf-8".toMediaTypeOrNull(),
                jsonRequestBody
            )

            val client = OkHttpClient()
            val url = HttpUrl.Builder()
                .scheme("http")
                .host("47.121.185.247")
                .port(8888)
                .addEncodedPathSegment("testWork")
                .addEncodedPathSegment("saveStudentAnswer")
                .build()

            val token = prefs.token

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .header("satoken", "$token")
                .build()

            try {
                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    _submitResult.postValue(
                        SubmitResult(
                            testId = testId,
                            correctAnswersCount = correctAnswersCount,
                            totalQuestionsCount = questionList.size,
                            isCorrectList = isCorrectList,
                            timeTaken = timeTaken
                        )
                    )
                } else {
                    _toastMessage.postValue("提交答案失败，请稍后重试")
                }
            } catch (e: IOException) {
                _toastMessage.postValue("提交答案失败，请稍后重试")
            }
        }
    }
}
