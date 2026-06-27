package com.example.teachertestwork

import android.os.Bundle
import android.util.Log
import androidx.recyclerview.widget.GridLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.example.teachertestwork.adapters.QuestionCardAdapter
import com.example.teachertestwork.adapters.QuestionViewPage2Adapter
import com.example.teachertestwork.databinding.ItemQuestionListItemBinding
import com.example.teachertestwork.pojo.QuestionInfo

class BankDetailsActivity : BaseActivity() {
    private lateinit var binding: ItemQuestionListItemBinding
    private lateinit var questionInfoList: MutableList<QuestionInfo>
    private lateinit var adapter: QuestionCardAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ItemQuestionListItemBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //返回
        binding.back.setOnClickListener {
            finish()
        }
        //右边卡片
        questionInfoListInit()
        adapter = QuestionCardAdapter(questionInfoList.size,
            object :QuestionCardAdapter.ClickInterface{
                override fun clickMethod(position: Int) {
                    binding.viewpage2.setCurrentItem(position,true)
                }
            })
        binding.recyclerViewAnswerCard.adapter = adapter
        binding.recyclerViewAnswerCard.layoutManager = GridLayoutManager(binding.root.context,5)

        //题目详情
        binding.viewpage2.adapter = QuestionViewPage2Adapter(questionInfoList)

        //监听viewpage2的滑动
        val pageChangeCallback = object : ViewPager2.OnPageChangeCallback() {
            override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
                // 页面正在滚动时调用
            }
            override fun onPageSelected(position: Int) {
                // 页面已被选中时调用
                // position 是当前显示的页面的索引
                Log.d("ViewPager2", "Current page: $position")
                adapter.updateSelectedId(position)
            }
            override fun onPageScrollStateChanged(state: Int) {
                // 页面滚动状态改变时调用
                // state 表示滚动状态，0 表示静止，1 表示正在拖动，2 表示滚动
            }
        }
        // 注册回调
        binding.viewpage2.registerOnPageChangeCallback(pageChangeCallback)


    }

    private fun questionInfoListInit() {
        questionInfoList = mutableListOf(
            QuestionInfo("如图，平行四边形 ABCD的对角线交于点0，且 AB=5，AOCD 的周长为 23,则平行四边形BCD的两条对角线的和是",
                R.drawable.question_img1,
                mutableListOf("18","28","36","46"),
                "36",1),
            QuestionInfo("如图，将矩形ABCD沿直线E折叠(点E在DC边上)，折叠后顶点D恰好落在边BC上的点F处，若AD=10，AB=8，则CE的长为",
                R.drawable.question_img2,
                mutableListOf("5","4","3","2"),
                "3",1),
            QuestionInfo("小李和小陆从A地出发，骑自行车沿同一条路行驶到B地，他们离出发地的距离 s(单位:km)和行驶时间:(单位:h)之间的函数关系的图象如图所示，根据图中信息，有下列说法:\n" +
                    "(1)他们都行驶了 20 km;\n" +
                    "(2)小陆全程共用了 1.5h;*\n" +
                    "(3)小李和小陆相遇后，小李的速度小于小陆的速度;\n" +
                    "(4)小李在途中停留了 0.5h.\n" +
                    "其中正确的有",
                R.drawable.question_img3,
                mutableListOf("4个","3个","2个","1个"),
                "4个",1),
            QuestionInfo("某小组5名同学在一周内参加家务劳动的时间如下表所示，关于“劳动时间的这组数据，下列说法正确的是",
                R.drawable.question_img4,
                mutableListOf("中位数是 4，平均数是 3.75","众数是 4，平均数是 3.75","中位数是 4，平均数是 3.8","众数是 2，平均数是 3.8"),
                "C",1),
            QuestionInfo("下表记录了甲、乙、丙、丁四名跳远运动员选拔赛成绩的平均数x与方差。根据表中数据，要从中选择一名成绩好又发挥稳定的运动员参加比赛，应该选择：",
                R.drawable.question_img5,
                mutableListOf("甲","乙","丙","丁"),
                "甲",1),
            QuestionInfo("题目6",
                null,
                null,
                "1",4),
            QuestionInfo("题目7",
                null,
                null,
                "1",4),
            QuestionInfo("题目8",
                null,
                null,
                "1",4),
            QuestionInfo("题目9",
                null,
                null,
                "1",4),
            QuestionInfo("题目10",
                null,
                null,
                "1",4),
            QuestionInfo("题目11",
                null,
                null,
                "1",4),
            QuestionInfo("题目12",
                null,
                null,
                "1",4),
        )
    }
}