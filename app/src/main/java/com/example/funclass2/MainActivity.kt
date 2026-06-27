package com.example.funclass2

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager.widget.ViewPager
import com.example.funclass2.FragmentAdapter.MyFragmentPagerAdapter
import com.example.funclass2.data.local.PreferencesManager
import com.example.funclass2.viewmodel.MainViewModel
import com.example.funclass2.viewmodel.ViewModelFactory
import q.rorbin.verticaltablayout.VerticalTabLayout
import q.rorbin.verticaltablayout.widget.ITabView
import q.rorbin.verticaltablayout.widget.ITabView.TabIcon
import q.rorbin.verticaltablayout.widget.ITabView.TabIcon.Builder
import q.rorbin.verticaltablayout.widget.QTabView

class MainActivity : BaseActivity() {

    private lateinit var viewPager: ViewPager
    private lateinit var tabLayout: VerticalTabLayout
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var helloText: TextView
    private lateinit var loginText: TextView
    private lateinit var userNameText: TextView
    private lateinit var userIdText: TextView
    private lateinit var fragAdapter: MyFragmentPagerAdapter
    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = PreferencesManager(applicationContext)
        viewModel = ViewModelProvider(this, ViewModelFactory(prefs))[MainViewModel::class.java]

        init()
        observeViewModel()
        setupTabLayout()
    }

    override fun onStart() {
        super.onStart()
        val prefs = PreferencesManager(applicationContext)
        viewModel.refreshState(prefs)
    }

    private fun observeViewModel() {
        viewModel.uiState.observe(this) { state ->
            if (state.isLoggedIn) {
                val userName = state.realName
                val userRole = state.userRole

                if (userRole == "1") {
                    helloText.text = "你好!${userName}同学!"
                } else if (userRole == "2") {
                    drawerLayout.setBackgroundColor(Color.parseColor("#F7EBDA"))
                    helloText.text = "你好!${userName}老师!"
                    fragAdapter.updateFragment(viewPager)
                }

                loginText.text = "欢迎来到趣学课堂!"
                loginText.isEnabled = false
                userNameText.text = state.realName
                userIdText.text = "学号:${state.userId}"

                val classroomPrefs = getSharedPreferences("classroom_prefs", Context.MODE_PRIVATE)
                classroomPrefs.edit().putString("realName", state.realName).apply()

                setupTabLayout()
            }
        }
    }

    private fun init() {
        viewPager = findViewById(R.id.viewpager)
        fragAdapter = MyFragmentPagerAdapter(supportFragmentManager)
        viewPager.adapter = fragAdapter

        tabLayout = findViewById(R.id.tabLayout)
        drawerLayout = findViewById<DrawerLayout>(R.id.drawer_layout)
        drawerLayout.setScrimColor(Color.TRANSPARENT)
        helloText = findViewById(R.id.helloText)
        loginText = findViewById(R.id.loginText)
        userNameText = findViewById(R.id.userName)
        userIdText = findViewById(R.id.userid)

        helloText.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.END)
        }

        loginText.setOnClickListener {
            startLoginActivity()
        }
    }

    private fun startLoginActivity() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
    }

    private fun setupTabLayout() {
        val iconBuilder1 = Builder()
        val icon1 = iconBuilder1.setIcon(R.drawable.homeselected, R.drawable.home)
            .setIconSize(40, 40)
            .build()

        val iconBuilder2 = Builder()
        val icon2 = iconBuilder2.setIcon(R.drawable.appsselected, R.drawable.apps)
            .setIconSize(40, 40)
            .build()

        val iconBuilder3 = Builder()
        val icon3 = iconBuilder3.setIcon(R.drawable.noteseled, R.drawable.note)
            .setIconSize(40, 40)
            .build()

        val iconBuilder4 = Builder()
        val icon4 = iconBuilder4.setIcon(R.drawable.myselected, R.drawable.my)
            .setIconSize(40, 40)
            .build()

        val qTabView1 = createTabView(icon1)
        val qTabView2 = createTabView(icon2)
        val qTabView3 = createTabView(icon3)
        val qTabView4 = createTabView(icon4)

        tabLayout.setupWithViewPager(viewPager)
        tabLayout.removeAllTabs()
        tabLayout.addTab(qTabView1)
        tabLayout.addTab(qTabView2)
        tabLayout.addTab(qTabView3)
        tabLayout.addTab(qTabView4)
    }

    private fun createTabView(icon: ITabView.TabIcon): QTabView {
        val tabView = QTabView(this)
        tabView.setIcon(icon)
        tabView.setBackgroundColor(Color.TRANSPARENT)
        return tabView
    }
}
