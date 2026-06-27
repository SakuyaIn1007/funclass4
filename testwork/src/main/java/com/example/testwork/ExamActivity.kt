package com.example.testwork

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.example.testwork.adapters.AnswerCardAdapter
import com.example.testwork.adapters.QuestionsPagerAdapter
import com.example.testwork.databinding.ActivityExamBinding
import com.example.testwork.pojo.QuestionFormatted
import com.example.testwork.viewmodel.ExamViewModel
import android.app.AlertDialog
import android.util.Log
import java.util.concurrent.TimeUnit

class ExamActivity : BaseActivity() {

    private lateinit var binding: ActivityExamBinding
    private var testId = 0
    private val questionList = ArrayList<QuestionFormatted>()
    private val answeredQuestions = HashSet<Int>()
    private lateinit var questionsPagerAdapter: QuestionsPagerAdapter
    private lateinit var countDownTimer: CountDownTimer
    private var isCorrectList = mutableListOf<Boolean>()

    private lateinit var viewModel: ExamViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExamBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = org.jxxy.debug.common.data.PreferencesManager(this)
        viewModel = ViewModelProvider(this, org.jxxy.debug.common.data.BaseViewModelFactory(prefs))
            .get(ExamViewModel::class.java)

        observeViewModel()

        testId = intent.getIntExtra("examId", 0)
        viewModel.loadQuestions(testId)

        binding.recyclerViewAnswerCard.layoutManager = GridLayoutManager(this, 5)

        startCountDownTimer(30)

        binding.ivSubmitHomeworkAnswer.setOnClickListener {
            compareAnswers()
        }

        binding.ivExamBack.setOnClickListener {
            showExitDialog()
        }
    }

    private fun observeViewModel() {
        viewModel.questions.observe(this) { questions ->
            questionList.clear()
            questionList.addAll(questions)

            questionsPagerAdapter = QuestionsPagerAdapter(this@ExamActivity, questionList)
            binding.viewPagerQuestions.adapter = questionsPagerAdapter

            val answerCardAdapter = AnswerCardAdapter(questionList, answeredQuestions) { position ->
                binding.viewPagerQuestions.currentItem = position
            }
            binding.recyclerViewAnswerCard.adapter = answerCardAdapter
        }

        viewModel.toastMessage.observe(this) { msg ->
            Toast.makeText(this@ExamActivity, msg, Toast.LENGTH_SHORT).show()
        }
    }

    private fun showExitDialog() {
        val dialogBuilder = AlertDialog.Builder(this)
        dialogBuilder.setTitle("提示")
        dialogBuilder.setMessage("正在考试中，中途退出考试，可能导致本次考试成绩无效！")

        dialogBuilder.setPositiveButton("确认退出考试") { dialog, _ ->
            finish()
            dialog.dismiss()
        }

        dialogBuilder.setNegativeButton("继续考试") { dialog, _ ->
            dialog.dismiss()
        }

        dialogBuilder.setCancelable(false)
        val alertDialog = dialogBuilder.create()
        alertDialog.show()
    }

    private fun startCountDownTimer(minutes: Int) {
        countDownTimer = object : CountDownTimer(TimeUnit.MINUTES.toMillis(minutes.toLong()), 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = millisUntilFinished / 1000 / 60
                val seconds = millisUntilFinished / 1000 % 60
                binding.tvTimer.text = String.format("%02d:%02d", minutes, seconds)
            }

            override fun onFinish() {
                showTimeUpDialog()
            }
        }.start()
    }

    private fun showTimeUpDialog() {
        val dialogBuilder = AlertDialog.Builder(this)
        dialogBuilder.setTitle("考试结束")
        dialogBuilder.setMessage("考试时间已到!强制交卷!!!")
        dialogBuilder.setPositiveButton("确认交卷") { dialog, _ ->
            binding.ivSubmitHomeworkAnswer.performClick()
            dialog.dismiss()
        }
        dialogBuilder.setCancelable(false)
        val alertDialog = dialogBuilder.create()
        alertDialog.show()
    }

    fun setAnswered(questionId: Int) {
        answeredQuestions.add(questionId)
        binding.recyclerViewAnswerCard.adapter?.notifyDataSetChanged()
    }

    private fun compareAnswers() {
        val userAnswers = questionsPagerAdapter.getUserAnswers()

        var correctAnswersCount = 0

        questionList.forEachIndexed { index, question ->
            isCorrectList.add(index, false)
            if (index < userAnswers.size) {
                val correctAnswers = question.answers.map { it.toInt() }
                val userAnswer = userAnswers[index]

                if (userAnswer == correctAnswers) {
                    correctAnswersCount++
                    isCorrectList.removeAt(index)
                    isCorrectList.add(index, true)
                }
            }
        }

        val resultIntent = Intent().apply {
            putExtra("navigateToHomework", true)
            putExtra("testId", testId)
            putExtra("correctAnswersCount", correctAnswersCount)
            putExtra("totalQuestionsCount", questionList.size)
            putExtra("timeTaken", intent.getLongExtra("timeTaken", 0L))
            val isCorrectArray = isCorrectList.toBooleanArray()
            putExtra("isCorrectArray", isCorrectArray)
        }
        setResult(1, resultIntent)
        finish()
    }
}
