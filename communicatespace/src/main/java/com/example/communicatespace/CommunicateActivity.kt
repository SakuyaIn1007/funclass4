package com.example.communicatespace
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions
import com.example.communicatespace.adapter.MyPagerAdapter
import com.example.communicatespace.databinding.ActivityMainCommnuicateBinding
import com.example.communicatespace.defItems.CircleWithBorderTransformation
import com.example.communicatespace.defItems.NoSwipeableViewPager
import com.google.gson.Gson
import q.rorbin.verticaltablayout.VerticalTabLayout
import q.rorbin.verticaltablayout.widget.ITabView
import q.rorbin.verticaltablayout.widget.ITabView.TabIcon.Builder
import q.rorbin.verticaltablayout.widget.QTabView
import q.rorbin.verticaltablayout.widget.TabView

class CommunicateActivity : BaseActivity() {
    private lateinit var binding: ActivityMainCommnuicateBinding
    private lateinit var mViewPager: NoSwipeableViewPager
    private lateinit var mTabLayout:VerticalTabLayout
    private lateinit var gson: Gson

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        init()
        gson=Gson()
    }
    fun init(){
        binding = ActivityMainCommnuicateBinding.inflate(layoutInflater)
        setContentView(binding.root)
        mViewPager=binding.fragment
        mViewPager.adapter = MyPagerAdapter(supportFragmentManager)
        mTabLayout=binding.tabLayout
        binding.back.setOnClickListener {
            finish()
        }
        binding.plus.setOnClickListener {
            startLoadActivity()
        }
        val sharedPreferences =
            binding.root.context.getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
        val personalId=sharedPreferences.getString("realName","")
        val headImg=sharedPreferences.getString("headimg","")
        val borderWidth = 10f  // 边框宽度
        val borderColor = Color.WHITE  // 边框颜色
        val requestOptions = RequestOptions()
            .transform(CircleWithBorderTransformation(borderWidth, borderColor))
        Glide.with(this)
            .load(headImg)
            .apply(requestOptions)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(binding.personalAvatar)

        binding.personalId.text= "$personalId"
        setTabLayout()
    }

    private fun startLoadActivity() {
        val intent = Intent(this, LoadActivity::class.java)
        startActivity(intent)
    }
    private fun setTabLayout(){

        val iconBuilder1 = Builder()
        val icon1 = iconBuilder1.setIcon(R.drawable.mulud, R.drawable.mulu)
            .setIconSize(60, 60)
            .build()

        val iconBuilder2 = Builder()
        val icon2 = iconBuilder2.setIcon(R.drawable.xinjiad, R.drawable.xinjia)
            .setIconSize(60, 60)
            .build()

        val iconBuilder3 = Builder()
        val icon3 = iconBuilder3.setIcon(R.drawable.com_hot_blue, R.drawable.com_hot)
            .setIconSize(60, 60)
            .build()

        val iconBuilder4 = Builder()
        val icon4 = iconBuilder4.setIcon(R.drawable.woded, R.drawable.wode)
            .setIconSize(60, 60)
            .build()

        val qTabView1 = createTabView(icon1)
        val qTabView2 = createTabView(icon2)
        val qTabView3 = createTabView(icon3)
        val qTabView4 = createTabView(icon4)
        mTabLayout.setupWithViewPager(mViewPager)
        mTabLayout.removeAllTabs()
        mTabLayout.addTab(qTabView1)
        mTabLayout.addTab(qTabView2)
        mTabLayout.addTab(qTabView3)
        mTabLayout.addTab(qTabView4)

    }

    private fun createTabView(icon: ITabView.TabIcon): TabView {
        val tabView = QTabView(this)
        tabView.setIcon(icon)
        tabView.setBackgroundColor(Color.TRANSPARENT)
        return tabView
    }
    // 扩展函数将 dp 转换为 px
}
