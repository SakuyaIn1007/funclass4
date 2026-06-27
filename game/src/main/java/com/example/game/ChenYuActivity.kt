package com.example.game

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewTreeObserver
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.airbnb.lottie.LottieAnimationView
import com.example.game.Adapter.ChenYuBtnAdapter
import com.example.game.databinding.ActivityChenyuBinding
import com.example.game.defItems.NoScrollGridLayoutManager
import kotlin.random.Random

class ChenYuActivity : BaseActivity() {

    // 成语列表示例
    private val idiomMap = mapOf(
        "卧虎藏龙" to "比喻隐藏着未被发现的人才或潜在的力量。",
        "珠光宝气" to "形容佩戴华丽的饰物，富贵奢华。",
        "狐假虎威" to "比喻依仗别人的威势来吓唬人。",
        "龙飞凤舞" to "形容书法笔势雄健，或形容活泼生动的情景。",
        "虎头蛇尾" to "比喻做事有始无终，开始时气势很大，最后却草草收场。",
        "心旷神怡" to "形容心情愉快，精神舒畅。",
        "心平气和" to "形容心情平静，态度温和。",
        "目不转睛" to "形容注视得非常专注。",
        "呆若木鸡" to "形容惊呆、愣住的样子。",
        "眉开眼笑" to "形容非常高兴的样子。",
        "愁眉苦脸" to "形容非常忧愁或痛苦的表情。",
        "愁眉紧锁" to "形容因忧虑而皱起的眉头。",
        "目瞪口呆" to "形容惊讶得呆住了。",
        "垂头丧气" to "形容因失败或失落而情绪低落。"
    )

    private lateinit var binding: ActivityChenyuBinding
    private lateinit var adapter: ChenYuBtnAdapter
    private lateinit var timer:CountDownTimer
    private lateinit var progressBar: ProgressBar
    val totalTime=60*1000L

    // 当前成语
    private var currentIdiom = ""
    private var score = 0
    private lateinit var charArray:Array<TextView>
    private val lastCharStates = mutableListOf<String>()
    private lateinit var tvCountdown:TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChenyuBinding.inflate(layoutInflater)
        setContentView(binding.root)
        progressBar=binding.progressBar
        val skipBtn = binding.mode2
        val resetBtn=binding.mode1
        tvCountdown=binding.tvCountdown
        skipBtn.setOnClickListener {
            initGame()
        }
        resetBtn.setOnClickListener {
            resetAnswer()
        }
        charArray = arrayOf(binding.answer1, binding.answer2, binding.answer3, binding.answer4)
        binding.backIdiom.setOnClickListener {
            timer.cancel()
            finish()
        }
        charArray.forEach { textView ->
            textView.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    checkIdiom(charArray)
                }

                override fun afterTextChanged(s: Editable?) {}
            })
        }

        val constraintLayout = binding.recyclerViewGrid
        constraintLayout.viewTreeObserver.addOnGlobalLayoutListener(
            object : ViewTreeObserver.OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    constraintLayout.viewTreeObserver.removeOnGlobalLayoutListener(this)
                    val layoutWidth = constraintLayout.width
                    setupRecyclerView(layoutWidth)

                }
            }
        )

        // 初始化游戏

    }
    private fun showResult(){
        AlertDialog.Builder(this)
            .setTitle("本次闯关已结束")
            .setMessage("恭喜你取得了${score}的高分")
            .setPositiveButton("返回"){dialog,_->
                dialog.dismiss()
                finish()
            }
            .setCancelable(false)
            .show()
    }

    private fun setupRecyclerView(layoutWidth: Int) {
        val spanCount = 8
        val itemWidth = calculateItemWidth(layoutWidth, spanCount)

        // 设置 GridLayoutManager
        val layoutManager = NoScrollGridLayoutManager(this, spanCount)
        binding.recyclerView.layoutManager = layoutManager

        adapter = ChenYuBtnAdapter(mutableListOf())
        binding.recyclerView.adapter = adapter

        // 更新 item 宽度
        adapter.setItemWidth(itemWidth)

        adapter.setOnCharClickListener { char ->
            // Find the first empty TextView in answerViews and set the clicked char
            val emptyView = charArray.find { it.text.isEmpty() }
            if (emptyView != null) {
                // Save the current state before setting new char
                saveCurrentState()
                emptyView.text = char.toString()
            }
        }
        //倒计时
        timer=object : CountDownTimer(totalTime, 1000) {

            override fun onTick(millisUntilFinished: Long) {
                val secondsRemaining = millisUntilFinished / 1000
                tvCountdown.text = "剩余时间(${secondsRemaining}秒)"
                val progress = (( totalTime- millisUntilFinished).toFloat() / totalTime * 100).toInt()
                progressBar.progress = progress
            }

            override fun onFinish() {
                // 倒计时结束后的操作
                tvCountdown.text = "剩余时间(0秒)"
                progressBar.progress = 100
                showResult()
            }

        }.start()
        initGame()
    }

    private fun calculateItemWidth(layoutWidth: Int, spanCount: Int): Int {
        val itemSpacingPx = resources.getDimensionPixelSize(R.dimen.item_spacing) // 如果有间距
        val totalSpacing = (spanCount - 1) * itemSpacingPx
        return (layoutWidth - totalSpacing) / spanCount
    }
    private fun initGame() {
        val idiomEntry = idiomMap.entries.random()
        currentIdiom = idiomEntry.key
        updateIdiomTextView(currentIdiom)
        updateScore(0)

        val selectedChars = mutableSetOf<Char>()
        currentIdiom.forEach { char ->
            selectedChars.add(char)
        }

        // 确保总共 24 个唯一字符
        val allChars = mutableSetOf<Char>()
        while (selectedChars.size < 24) {
            val randomIdiom = idiomMap.keys.random()
            randomIdiom.forEach { char ->
                if (selectedChars.size < 24) {
                    selectedChars.add(char)
                }
            }
        }

        // 如果选中的字符少于 24 个，补全至 24 个
        while (selectedChars.size < 24) {
            val randomIdiom = idiomMap.keys.random()
            randomIdiom.forEach { char ->
                if (selectedChars.size < 24) {
                    selectedChars.add(char)
                }
            }
        }

        // 打乱字符顺序
        val shuffledChars = selectedChars.shuffled().toMutableList()
        // 更新适配器的数据
        adapter.updateData(shuffledChars)
        resetAnswer()
    }

    private fun checkIdiom(charArray: Array<TextView>) {
        val userIdiom = charArray.joinToString("") { it.text.toString() }

        if (userIdiom.length == 4 && idiomMap.contains(userIdiom)) {
            showCorrectAnimation()
            updateScore(10)
            charArray.forEach { it.text = "" }

            initGame() // 自动开始新成语
        }
    }

    private fun updateIdiomTextView(idiom: String) {
        binding.idiomTextView.text = idiomMap[idiom] ?: ""
    }

    private fun updateScore(points: Int) {
        score += points
        binding.idiomCorrect.text = "得分: $score"
    }
    private fun saveCurrentState() {
        val currentState = charArray.joinToString("") { it.text.toString() }
        lastCharStates.add(currentState)
    }

    private fun resetAnswer() {
        if (lastCharStates.isNotEmpty()) {
            val lastState = lastCharStates.removeAt(lastCharStates.size - 1)
            charArray.forEachIndexed { index, textView ->
                if (index < lastState.length) {
                    textView.text = lastState[index].toString()
                } else {
                    textView.text = ""
                }
            }
        } else {
            charArray.forEach { it.text = "" }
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
            }
        })
    }
}
