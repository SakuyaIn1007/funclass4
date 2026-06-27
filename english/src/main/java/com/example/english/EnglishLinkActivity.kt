package com.example.english

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.os.Bundle
import android.os.CountDownTimer
import android.speech.tts.TextToSpeech
import android.speech.tts.TextToSpeech.OnInitListener
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.view.get
import com.airbnb.lottie.LottieAnimationView

import com.example.english.databinding.ActivityEnglishLinkBinding
import com.example.english.link.LetterGridView
import com.example.english.link.LetterGridView.LetterViewOnClickListener
import java.util.Locale

class EnglishLinkActivity : BaseActivity(),OnInitListener{
    private lateinit var binding: ActivityEnglishLinkBinding
    private lateinit var letterGridView: LetterGridView
    private lateinit var progressBar: ProgressBar
    private lateinit var w1:TextView
    private lateinit var w2:TextView
    private lateinit var w3:TextView
    private lateinit var w4:TextView
    private lateinit var timer: CountDownTimer
    private lateinit var tvCountdown: TextView
    private lateinit var textToSpeech: TextToSpeech
    private var wordList= listOf("word","happy","apple", "banana", "cherry", "date", "fig", "grape", "kiwi", "lemon")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityEnglishLinkBinding.inflate(layoutInflater)
        setContentView(binding.root)
        tvCountdown=binding.tvCountdown
        progressBar=binding.progressBar
        val totalTime=120000
        timer=object : CountDownTimer(120000, 1000) {

            override fun onTick(millisUntilFinished: Long) {
                // 计算剩余时间
                val minutes = (millisUntilFinished / 60000).toInt()
                val seconds = (millisUntilFinished % 60000 / 1000).toInt()
                val progress = (( totalTime- millisUntilFinished).toFloat() / totalTime * 100).toInt()
                progressBar.progress = progress
                // 格式化时间
                val timeFormatted = String.format("%02d:%02d", minutes, seconds)

                // 更新 TextView
                tvCountdown.text = timeFormatted
            }

            override fun onFinish() {
                showAnimation()
                tvCountdown.text = "00:00"
                progressBar.progress=100
                timer.cancel()
                finish()
            }

        }.start()

        w1=binding.word1
        w2=binding.word2
        w3=binding.word3
        w4=binding.word4

        textToSpeech = TextToSpeech(this, this)
        w1.setOnClickListener {
            val text = w1.text.toString()
            speakText(text)
        }
        w2.setOnClickListener {
            val text = w2.text.toString()
            speakText(text)
        }
        w3.setOnClickListener {
            val text = w3.text.toString()
            speakText(text)
        }
        w4.setOnClickListener {
            val text = w4.text.toString()
            speakText(text)
        }
        letterGridView=binding.lgl
        val randomElements=getRandomElements(wordList,4)
        w1.text=randomElements[0]
        w2.text=randomElements[1]
        w3.text=randomElements[2]
        w4.text=randomElements[3]
        binding.backLink.setOnClickListener {
            finish()
        }
        randomElements.forEach {
            letterGridView.setWords(it)
        }
        letterGridView.LetterViewOnClickListener()
    }
    fun <T> getRandomElements(list: List<T>, count: Int): List<T> {
        if (count > list.size) throw IllegalArgumentException("Count cannot be more than the size of the list")
        return list.shuffled().take(count)
    }
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val langResult = textToSpeech.setLanguage(Locale.US)
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                // 处理语言不支持的情况
            }
        } else {
            // 处理初始化失败的情况
        }
    }

    private fun speakText(text: String) {
        textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    override fun onDestroy() {
        super.onDestroy()
        textToSpeech.stop()
        textToSpeech.shutdown()
    }
    private fun showAnimation() {
        val animationView: LottieAnimationView = binding.correctAnimationView
        animationView.visibility = View.VISIBLE
        animationView.z=1f
        animationView.setAnimation(R.raw.animation2)
        animationView.playAnimation()
        animationView.addAnimatorListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                animationView.visibility = View.GONE
            }
        })
    }
}


private fun LetterGridView.onFocusChangeListener(value: () -> Unit) {

}
