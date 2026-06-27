package com.example.clock.viewmodel

import android.os.CountDownTimer
import android.os.Handler
import android.os.SystemClock
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.clock.R
import com.example.clock.TimerState
import org.jxxy.debug.common.base.BaseViewModel

class ClockViewModel : BaseViewModel() {

    private val _countdownText = MutableLiveData<String>().apply { value = "00:00" }
    val countdownText: LiveData<String> = _countdownText

    private val _timerState = MutableLiveData(TimerState.COUNTDOWN)
    val timerState: LiveData<TimerState> = _timerState

    private val _progress = MutableLiveData(0)
    val progress: LiveData<Int> = _progress

    private val _progressMax = MutableLiveData(0)
    val progressMax: LiveData<Int> = _progressMax

    private val _tomatoCount = MutableLiveData(0)
    val tomatoCount: LiveData<Int> = _tomatoCount

    private val _immersiveTime = MutableLiveData(0)
    val immersiveTime: LiveData<Int> = _immersiveTime

    private val _isRunning = MutableLiveData(false)
    val isRunning: LiveData<Boolean> = _isRunning

    private val _isBreak = MutableLiveData(false)
    val isBreak: LiveData<Boolean> = _isBreak

    private val _startButtonText = MutableLiveData("开始")
    val startButtonText: LiveData<String> = _startButtonText

    private val _secondButtonText = MutableLiveData("休息")
    val secondButtonText: LiveData<String> = _secondButtonText

    private val _progressDrawableResId = MutableLiveData(R.drawable.progressbar_background)
    val progressDrawableResId: LiveData<Int> = _progressDrawableResId

    private val _navigateBackEvent = MutableLiveData(0)
    val navigateBackEvent: LiveData<Int> = _navigateBackEvent

    private var countDownTimer: CountDownTimer? = null
    var time: Long = 0
    private var breakTime: Long = 0

    private val handler = Handler()
    private var beginTime: Long = 0
    private var elapsedTime: Long = 0

    private val updateTimeTask = object : Runnable {
        override fun run() {
            val currentTime = SystemClock.elapsedRealtime()
            elapsedTime = currentTime - beginTime
            val minutes = ((elapsedTime / (1000 * 60)) % 60).toInt()
            val seconds = ((elapsedTime / 1000) % 60).toInt()
            _countdownText.value = String.format("%02d:%02d", minutes, seconds)
            handler.postDelayed(this, 1000)
        }
    }

    fun setTimes(totalTime: Long, breakT: Long) {
        time = totalTime
        breakTime = breakT
    }

    fun startCountdown() {
        _timerState.value = TimerState.COUNTDOWN
        _isBreak.value = false
        _progressDrawableResId.value = R.drawable.progressbar_background
        _progressMax.value = (time / 1000).toInt()
        _progress.value = _progressMax.value ?: 0
        _startButtonText.value = "继续"
        _secondButtonText.value = "休息"
        startTimer()
    }

    private fun startTimer() {
        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(time, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                time = millisUntilFinished
                _progress.value = (time / 1000).toInt()
                updateTimerText()
            }

            override fun onFinish() {
                _isRunning.value = false
                _tomatoCount.value = (_tomatoCount.value ?: 0) + 1
                _immersiveTime.value = (_immersiveTime.value ?: 0) + 1
                stopCountdown()
            }
        }.start()
        _isRunning.value = true
    }

    private fun updateTimerText() {
        val minutes = (time / 1000) / 60
        val seconds = (time / 1000) % 60
        _countdownText.value = String.format("%02d:%02d", minutes, seconds)
    }

    fun addTime(millis: Long) {
        countDownTimer?.cancel()
        time += millis
        startCountdown()
    }

    fun setBreak() {
        _timerState.value = TimerState.BREAK
        _isBreak.value = true
        _progressDrawableResId.value = R.drawable.progressbar_background1
        countDownTimer?.cancel()
        time = breakTime
        countDownTimer()
    }

    private fun countDownTimer() {
        _progressMax.value = (time / 1000).toInt()
        _progress.value = _progressMax.value ?: 0
        updateTimerText()
        startTimer()
    }

    fun stopCountdown() {
        countDownTimer?.cancel()
        _isRunning.value = false
        _countdownText.value = "00:00"
        _progress.value = 0
        _timerState.value = TimerState.COUNTDOWN
        _isBreak.value = false
        _progressDrawableResId.value = R.drawable.progressbar_background
        _startButtonText.value = "开始"
        _secondButtonText.value = "休息"
        _navigateBackEvent.value = (_navigateBackEvent.value ?: 0) + 1
    }

    fun startStopwatch() {
        _timerState.value = TimerState.STOPWATCH
        countDownTimer?.cancel()
        beginTime = SystemClock.elapsedRealtime() - elapsedTime
        handler.post(updateTimeTask)
    }

    fun stopStopwatch() {
        handler.removeCallbacks(updateTimeTask)
    }

    fun resetStopwatch() {
        elapsedTime = 0
        _countdownText.value = "00:00"
        _timerState.value = TimerState.STOPWATCH
        handler.removeCallbacks(updateTimeTask)
    }

    override fun onCleared() {
        super.onCleared()
        countDownTimer?.cancel()
        handler.removeCallbacksAndMessages(null)
    }
}
