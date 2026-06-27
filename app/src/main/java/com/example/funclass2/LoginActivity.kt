package com.example.funclass2

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager.widget.ViewPager
import com.example.funclass2.FragmentAdapter.LoginFragmentPagerAdapter
import com.example.funclass2.data.local.PreferencesManager
import com.example.funclass2.viewmodel.LoginViewModel
import com.example.funclass2.viewmodel.ViewModelFactory

class LoginActivity : BaseActivity() {

    lateinit var viewModel: LoginViewModel
        private set

    private lateinit var viewPager: ViewPager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val prefs = PreferencesManager(applicationContext)
        viewModel = ViewModelProvider(this, ViewModelFactory(prefs))[LoginViewModel::class.java]

        init()
    }

    private fun init(){
        val rootView = findViewById<View>(android.R.id.content)
        rootView.setOnClickListener {
            hideKeyboard()
        }

        viewPager = findViewById(R.id.loginViewpager)
        viewPager.adapter = LoginFragmentPagerAdapter(supportFragmentManager)

        viewModel.navigateBack.observe(this) { shouldNavigate ->
            if (shouldNavigate) {
                goBack()
                viewModel.onNavigated()
            }
        }
    }

    fun switchViewPagerPage() {
        val nextPage = if (viewPager.currentItem == 0) 1 else 0
        viewPager.currentItem = nextPage
    }

    fun goBackWithBundle(bundle: Bundle) {
        val intent = Intent()
        intent.putExtras(bundle)
        setResult(Activity.RESULT_OK, intent)
        finish()
    }

    fun goBack() {
        finish()
    }

    private fun hideKeyboard() {
        val inputMethodManager =
            getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val currentFocusedView = currentFocus
        if (currentFocusedView != null) {
            inputMethodManager.hideSoftInputFromWindow(
                currentFocusedView.windowToken, InputMethodManager.HIDE_NOT_ALWAYS
            )
        }
    }
}
