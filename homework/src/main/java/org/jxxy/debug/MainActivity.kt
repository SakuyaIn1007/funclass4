package org.jxxy.debug
import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager.widget.ViewPager
import org.jxxy.debug.Adapter.MyFragmentPagerAdapter
import q.rorbin.verticaltablayout.VerticalTabLayout
import q.rorbin.verticaltablayout.widget.ITabView
import q.rorbin.verticaltablayout.widget.QTabView

class MainActivity : AppCompatActivity() {
    private lateinit var viewPager: ViewPager

    //     用于显示多个fragment
    private lateinit var tabLayout: VerticalTabLayout


    //    用于显示多个垂直的标签
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        init()
        setupTabLayout()
    }
    private fun init() {
        viewPager = findViewById(R.id.viewpager)
        tabLayout = findViewById(R.id.tabLayout)
        viewPager.adapter = MyFragmentPagerAdapter(supportFragmentManager)
    }
    private fun setupTabLayout() {  // 初始化并设置每个Tablayout的各个tab
        //1: 创建4个图标 ,用于tab的展示,每个图标都有选中未选中
        val iconBuilder1 = ITabView.TabIcon.Builder()
        val icon1 = iconBuilder1.setIcon(R.drawable.kaoshishi, R.drawable.kaoshi)
            .setIconSize(60, 60)
            .build()

        val iconBuilder2 = ITabView.TabIcon.Builder()
        val icon2 = iconBuilder2.setIcon(R.drawable.zuoyeye, R.drawable.zuoye)
            .setIconSize(60, 60)
            .build()

        val iconBuilder3 = ITabView.TabIcon.Builder()
        val icon3 = iconBuilder3.setIcon(R.drawable.cuotiti, R.drawable.cuoti)
            .setIconSize(60, 60)
            .build()

        val iconBuilder4 = ITabView.TabIcon.Builder()
        val icon4 = iconBuilder4.setIcon(R.drawable.myselected, R.drawable.my)
            .setIconSize(60, 60)
            .build()
        //2: 接着为每个图标创建QTabView实例, QTabView是TabLayout中 用于显示每个Tab的视图组件
        val qTabView1 = createTabView(icon1)
        val qTabView2 = createTabView(icon2)
        val qTabView3 = createTabView(icon3)
        val qTabView4 = createTabView(icon4)

        //3: 设置TabLayout和ViewPager关联=== 当用户切换tab时, ViewPager在的Fragment也会转换
        tabLayout.setupWithViewPager(viewPager)
        //3: 移除所有现有的tab,确保新的 tab 可以添加
        tabLayout.removeAllTabs()
        //4: 将之前创建的QTabView 添加到TabLayout中, 每个QtabView对应一个Tab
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
