package com.example.game


import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView
import com.example.game.databinding.ActivityMathBinding
import kotlin.random.Random


data class MathStory(val story: String, val background:String,val answer:String,val answerText: String,val drawable:Int)

class MathActivity : BaseActivity() {

    private lateinit var binding: ActivityMathBinding
    private lateinit var currentStory: MathStory
    private lateinit var tvCountdown:TextView
    private lateinit var timer: CountDownTimer
    private lateinit var progressBar: ProgressBar
    private val mathStories = listOf(
        MathStory(
            story="小兔子找到了一个箱子，上面写着：“箱子里有12个苹果，小兔子吃掉了3个苹果，然后又找来了4个朋友，每个朋友都吃掉了2个苹果。现在箱子里还剩下多少个苹果？”",
            background="在一个神秘的森林中，小动物们需要通过解答问题才能找到隐藏的宝藏。",
            answer = "1",
            answerText="12 - 3 - (4 * 2) = 12 - 3 - 8 = 1\n" +
                    "箱子里还剩下1个苹果。",
            drawable = R.drawable.question1),
        MathStory(
            story="勇敢的骑士遇到了一个怪物，怪物问：“如果你有1/2块蛋糕，给了你的朋友1/4块，你还剩下多少蛋糕？”",
            background = "在数学王国，骑士们需要通过解答分数和小数问题来打败怪物。",
            answer="1/4",
            answerText = "1/2 - 1/4 = 2/4 - 1/4 = 1/4\n" +
                    "骑士还剩下1/4块蛋糕。",
            drawable = R.drawable.question2)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMathBinding.inflate(layoutInflater)
        setContentView(binding.root)
        tvCountdown=binding.tvCountdown
        progressBar=binding.progressBar
        showRandomStory()
        val totalTime=60*1000L
        timer=object : CountDownTimer(totalTime, 1000) {

            override fun onTick(millisUntilFinished: Long) {
                val secondsRemaining = millisUntilFinished / 1000
                tvCountdown.text = "剩余时间(${secondsRemaining}秒)"
                val progress = (( totalTime- millisUntilFinished).toFloat() / totalTime * 100).toInt()
                progressBar.progress = progress
            }

            override fun onFinish() {
                tvCountdown.text = "剩余时间(0秒)"
                progressBar.progress = 100
                timer.cancel()
                finish()
            }

        }.start()
        binding.backLink.setOnClickListener {
            finish()
        }
        binding.submitButton.setOnClickListener {
            val userAnswer = binding.answerEditText.text.toString()
            checkAnswer(userAnswer)
        }
    }

    private fun showRandomStory() {
        currentStory = getRandomStory()
        binding.storyTextView.text = currentStory.story
        binding.backgroundTextView.text = currentStory.background
        binding.image.setImageResource(currentStory.drawable)
        binding.answerEditText.text.clear()
    }
    private fun getRandomStory(): MathStory {
        return mathStories[Random.nextInt(mathStories.size)]
    }

    private fun checkAnswer(userAnswer: String) {
        if (userAnswer == currentStory.answer) {
            showCorrectAnimation()
        } else {
            showAnswerExplanation(currentStory)
        }
    }

    private fun showCorrectAnimation() {
        val animationView: LottieAnimationView = binding.correctAnimationView
        animationView.visibility = View.VISIBLE
        animationView.z=1f
        animationView.setAnimation(R.raw.animation)
        animationView.playAnimation()
        animationView.addAnimatorListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                animationView.visibility = View.GONE
                showCorrectAnswerDialog()
            }
        })
    }
    private fun showCorrectAnswerDialog() {
        AlertDialog.Builder(this)
            .setTitle("正确!")
            .setMessage("恭喜你答对了!")
            .setPositiveButton("返回"){dialog,_->
                dialog.dismiss()
                finish()
            }
            .setCancelable(false)
            .show()
    }
    private fun showAnswerExplanation(story: MathStory) {
        AlertDialog.Builder(this)
            .setTitle("答案解析")
            .setMessage("你回答错误。正确答案是：${story.answer}\n${story.answerText}")
            .setPositiveButton("知道了") { dialog, _ ->
                dialog.dismiss()
                finish()
            }
            .setCancelable(false)
            .show()
    }
}