package com.example.english

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.airbnb.lottie.LottieAnimationView
import com.example.english.R
import com.example.english.databinding.ActivityEnglishWordBinding
import com.example.english.defItems.MyButton
import kotlin.random.Random

class EnglishWordActivity : BaseActivity() {
    private lateinit var binding: ActivityEnglishWordBinding

    private lateinit var randomWordTextView: TextView
    private lateinit var editWordEditText: EditText
    private lateinit var textResultTextView: TextView
    private lateinit var buttonSubmit: MyButton
    private lateinit var backLinkButton: MyButton

    private var currentWord: String = ""
    private val wordList = listOf(
        "apple", "banana", "cherry", "date", "elephant", "frog", "grape", "house", "igloo",
        "jacket", "kite", "lemon", "monkey", "night", "orange", "piano", "queen", "rabbit",
        "snake", "tiger", "umbrella", "violin", "whale", "xylophone", "yacht", "zebra","young"
    )
    private val validWords = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEnglishWordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        randomWordTextView = binding.randomWord
        editWordEditText = binding.editWord
        textResultTextView = binding.textResult
        buttonSubmit = binding.buttonSubmit
        backLinkButton = binding.backLink

        loadWordList()
        currentWord = getRandomWord()
        randomWordTextView.text = currentWord

        buttonSubmit.setOnClickListener {
            val enteredWord = editWordEditText.text.toString().trim()
            if (buttonSubmit.tag == getString(R.string.next)) {
                resetGame()
            } else if (isWordValid(currentWord, enteredWord)) {
                currentWord = enteredWord
                randomWordTextView.text = currentWord
                editWordEditText.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_light))
                showCorrectAnimation()
                textResultTextView.text = "正确"
                buttonSubmit.setBackgroundResource(R.drawable.word_next)
                buttonSubmit.tag = getString(R.string.next)
            } else {
                textResultTextView.text = "不正确，请再试一次"
                editWordEditText.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_light))
            }
        }

        backLinkButton.setOnClickListener {
            finish()
        }

        editWordEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                textResultTextView.text = ""
                randomWordTextView.setTextColor(ContextCompat.getColor(this@EnglishWordActivity, android.R.color.black))
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun loadWordList() {
        validWords.addAll(wordList.map { it.lowercase() })
    }

    private fun getRandomWord(): String {
        return wordList[Random.nextInt(wordList.size)]
    }

    private fun resetGame() {
        currentWord = getRandomWord()
        randomWordTextView.text = currentWord
        randomWordTextView.setTextColor(ContextCompat.getColor(this, android.R.color.black))
        buttonSubmit.setBackgroundResource(R.drawable.duiduidui)
        buttonSubmit.tag = getString(R.string.submit)
        textResultTextView.text = ""
        editWordEditText.text.clear()
    }

    private fun isWordValid(currentWord: String, enteredWord: String): Boolean {
        return enteredWord.isNotEmpty() &&
                enteredWord.startsWith(currentWord.last(), ignoreCase = true) &&
                validWords.contains(enteredWord.lowercase())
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
            }
        })
    }
}
