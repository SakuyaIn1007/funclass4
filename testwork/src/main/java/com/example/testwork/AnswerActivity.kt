package com.example.testwork

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.example.testwork.adapters.AnswerCardAdapter
import com.example.testwork.adapters.QuestionsPagerAdapter
import com.example.testwork.databinding.ActivityAnswerBinding
import com.example.testwork.fragments.QuestionFragment
import com.example.testwork.pojo.QuestionFormatted
import com.example.testwork.viewmodel.AnswerViewModel
import com.example.testwork.viewmodel.AnswerViewModel.SubmitResult
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.TimeUnit

class AnswerActivity : BaseActivity() {

    private lateinit var binding: ActivityAnswerBinding
    private var testId = 0
    private val questionList = ArrayList<QuestionFormatted>()
    private val answeredQuestions = HashSet<Int>()
    private lateinit var questionsPagerAdapter: QuestionsPagerAdapter
    private var timerRunning = false
    private var timeInSeconds = 0L
    private lateinit var handler: Handler

    private var viewpagePosition: Int? = null

    private lateinit var viewModel: AnswerViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnswerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = org.jxxy.debug.common.data.PreferencesManager(this)
        viewModel = ViewModelProvider(this, org.jxxy.debug.common.data.BaseViewModelFactory(prefs))
            .get(AnswerViewModel::class.java)

        observeViewModel()

        testId = intent.getIntExtra("testId", 0)
        viewModel.loadQuestions(testId)

        binding.recyclerViewAnswerCard.layoutManager = GridLayoutManager(this, 5)

        handler = Handler(Looper.getMainLooper())
        startTimer()

        binding.ivSubmitHomeworkAnswer.setOnClickListener {
            stopTimer()
            submitAnswer()
        }

        binding.ivHomeworkBack.setOnClickListener {
            finish()
        }

        penClick()

        binding.viewPagerQuestions.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                viewpagePosition = position
            }
        })
    }

    private fun observeViewModel() {
        viewModel.questions.observe(this) { questions ->
            questionList.clear()
            questionList.addAll(questions)

            questionsPagerAdapter =
                QuestionsPagerAdapter(this@AnswerActivity, questionList)
            binding.viewPagerQuestions.adapter = questionsPagerAdapter

            val answerCardAdapter =
                AnswerCardAdapter(questionList, answeredQuestions) { position ->
                    binding.viewPagerQuestions.currentItem = position
                }
            binding.recyclerViewAnswerCard.adapter = answerCardAdapter
        }

        viewModel.submitResult.observe(this) { result ->
            handleSubmitResult(result)
        }

        viewModel.toastMessage.observe(this) { msg ->
            Toast.makeText(this@AnswerActivity, msg, Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleSubmitResult(result: SubmitResult) {
        val resultIntent = Intent().apply {
            putExtra("navigateToHomework", true)
            putExtra("testId", result.testId)
            putExtra("correctAnswersCount", result.correctAnswersCount)
            putExtra("totalQuestionsCount", result.totalQuestionsCount)
            putExtra("timeTaken", intent.getLongExtra("timeTaken", 0L))
            val isCorrectArray = result.isCorrectList.toBooleanArray()
            putExtra("isCorrectArray", isCorrectArray)
        }
        setResult(1, resultIntent)
        finish()
    }

    private fun penClick() {
        var panstu = 0
        var easstu = 0

        binding.dv.setEraserMode(true)

        binding.pen.setOnClickListener {
            if (panstu == 0) {
                binding.dv.visibility = View.VISIBLE
                binding.pen.setImageResource(R.drawable.pen1et)
                binding.easer.visibility = View.VISIBLE
                binding.savenow.visibility = View.VISIBLE
                panstu = 1
                binding.easer.setImageResource(R.drawable.easer)
                easstu = 0
                binding.dv.setEraserMode(false)
            }
        }

        binding.easer.setOnClickListener {
            if (easstu == 0) {
                binding.easer.setImageResource(R.drawable.easeret)
                easstu = 1
                binding.pen.setImageResource(R.drawable.pen1)
                panstu = 0
                binding.dv.setEraserMode(true)
            }
        }

        binding.savenow.setOnClickListener {
            takeScreenshot()
            binding.easer.visibility = View.INVISIBLE
            binding.savenow.visibility = View.INVISIBLE
            binding.dv.setEraserMode(true)
            panstu = 0
            easstu = 0
            binding.dv.clearCanvas()
            binding.pen.setImageResource(R.drawable.pen1)
            binding.easer.setImageResource(R.drawable.easer)
            binding.dv.visibility = View.GONE
        }
    }

    private fun takeScreenshot() {
        val width = binding.viewPagerQuestions.width
        val height = binding.viewPagerQuestions.height

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        binding.viewPagerQuestions.draw(canvas)
        binding.dv.draw(canvas)

        val currentFragment = questionsPagerAdapter.getCurrentFragment(viewpagePosition!!) as? QuestionFragment
        currentFragment?.getAdapter()?.updateImageUri(bitmapToUri(binding.root.context, bitmap)!!)
    }

    private fun bitmapToUri(context: Context, bitmap: Bitmap): Uri? {
        val tempImgName = UUID.randomUUID().toString()
        val file = File(context.cacheDir, tempImgName)
        try {
            FileOutputStream(file).use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                outputStream.flush()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
        return Uri.fromFile(file)
    }

    private fun startTimer() {
        timerRunning = true
        handler.post(object : Runnable {
            override fun run() {
                if (timerRunning) {
                    timeInSeconds++
                    val minutes = TimeUnit.SECONDS.toMinutes(timeInSeconds)
                    val seconds = timeInSeconds - TimeUnit.MINUTES.toSeconds(minutes)
                    binding.tvTimer.text = String.format("%02d:%02d", minutes, seconds)
                    handler.postDelayed(this, 1000)
                }
            }
        })
    }

    private fun stopTimer() {
        timerRunning = false
    }

    fun setAnswered(questionId: Int) {
        answeredQuestions.add(questionId)
        binding.recyclerViewAnswerCard.adapter?.notifyDataSetChanged()
    }

    private fun submitAnswer() {
        val userAnswers = questionsPagerAdapter.getUserAnswers()
        viewModel.submitAnswers(
            testId = testId,
            userAnswers = userAnswers,
            questionList = questionList,
            answeredSize = answeredQuestions.size,
            timeTaken = intent.getLongExtra("timeTaken", 0L)
        )
    }
}
