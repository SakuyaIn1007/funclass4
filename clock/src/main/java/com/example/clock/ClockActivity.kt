package com.example.clock

import android.os.Bundle
import android.os.IBinder
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.clock.databinding.ActivityMainClockBinding
import com.example.clock.fragment.ClockFragment
import com.example.clock.fragment.CountdownFragment
import com.example.clock.viewmodel.ClockViewModel

class ClockActivity : BaseActivity() {
    private lateinit var binding: ActivityMainClockBinding
    private lateinit var viewModel: ClockViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainClockBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[ClockViewModel::class.java]

        setupViews()
        observeViewModel()
        showFragment(ClockFragment())
    }

    private fun setupViews() {
        binding.back.setOnClickListener {
            finish()
        }
        binding.startTime.setOnClickListener {
            onStartButtonClick()
        }
        binding.secondTime.setOnClickListener {
            onSecondButtonClick()
        }
    }

    private fun observeViewModel() {
        viewModel.progress.observe(this) { value ->
            binding.progress.progress = value
        }
        viewModel.progressMax.observe(this) { value ->
            binding.progress.max = value
        }
        viewModel.tomatoCount.observe(this) { value ->
            binding.count.text = value.toString()
        }
        viewModel.immersiveTime.observe(this) { value ->
            binding.immerseTime.text = value.toString()
        }
        viewModel.startButtonText.observe(this) { text ->
            binding.startTime.text = text
        }
        viewModel.secondButtonText.observe(this) { text ->
            binding.secondTime.text = text
        }
        viewModel.progressDrawableResId.observe(this) { resId ->
            binding.progress.progressDrawable = ContextCompat.getDrawable(this, resId)
        }
        viewModel.navigateBackEvent.observe(this) { event ->
            if (event > 0) {
                val fragment = supportFragmentManager.findFragmentById(R.id.fragment)
                if (fragment is CountdownFragment) {
                    val transaction = supportFragmentManager.beginTransaction()
                    transaction.remove(fragment)
                    transaction.replace(R.id.fragment, ClockFragment())
                    transaction.addToBackStack(null)
                    transaction.commit()
                }
            }
        }
    }

    private fun onStartButtonClick() {
        val currentFragment = supportFragmentManager.findFragmentById(R.id.fragment)
        if (currentFragment == null || currentFragment is ClockFragment) {
            val totalTime = (binding.setTextTime.text.toString().toIntOrNull() ?: 5) * 60000L
            val breakT = (binding.setTimeBreak.text.toString().toIntOrNull() ?: 5) * 60000L
            viewModel.setTimes(totalTime, breakT)
            viewModel.startCountdown()
            showFragment(CountdownFragment())
        } else if (currentFragment is CountdownFragment) {
            val extraMillis = binding.setTextTime.text.toString().toIntOrNull()?.let { it * 60000L } ?: 0L
            viewModel.addTime(extraMillis)
        }
    }

    private fun onSecondButtonClick() {
        val currentFragment = supportFragmentManager.findFragmentById(R.id.fragment)
        if (currentFragment is CountdownFragment) {
            binding.progress.progress = 0
            viewModel.setBreak()
        }
    }

    private fun showFragment(fragment: Fragment) {
        val fragmentManager = supportFragmentManager
        val transaction = fragmentManager.beginTransaction()
        transaction.replace(R.id.fragment, fragment)
        transaction.commit()
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (ev.action == MotionEvent.ACTION_DOWN) {
            val v = currentFocus
            if (isShouldHideInput(v, ev)) {
                hideSoftInput(v!!.windowToken)
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    private fun isShouldHideInput(v: View?, event: MotionEvent): Boolean {
        if (v != null && v is EditText) {
            val l = intArrayOf(0, 0)
            v.getLocationInWindow(l)
            val left = l[0]
            val top = l[1]
            val bottom = top + v.getHeight()
            val right = left + v.getWidth()
            return if (event.x > left && event.x < right && event.y > top && event.y < bottom) {
                false
            } else {
                true
            }
        }
        return false
    }

    private fun hideSoftInput(token: IBinder?) {
        if (token != null) {
            val im = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            im.hideSoftInputFromWindow(token, InputMethodManager.HIDE_NOT_ALWAYS)
        }
    }
}
