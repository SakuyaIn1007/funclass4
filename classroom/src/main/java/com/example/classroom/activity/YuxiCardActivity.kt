package com.example.classroom.activity

import android.graphics.Canvas
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.dingmouren.layoutmanagergroup.slide.SlideLayoutManager
import com.example.classroom.Info.CustomSlideLayoutManager
import com.example.classroom.Info.YuxiInfo
import com.example.classroom.R
import com.example.classroom.adapter.YuxiAdapter
import com.example.classroom.databinding.ActivityYuxiBinding

class YuxiCardActivity : Fragment() {
    private lateinit var binding: ActivityYuxiBinding
    private lateinit var list: MutableList<YuxiInfo>
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: YuxiAdapter
    private lateinit var slideLayoutManager: SlideLayoutManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = ActivityYuxiBinding.inflate(inflater, container, false)
        init()
        adapterInit()
        return binding.root
    }

    private fun init() {
        list = mutableListOf(
            YuxiInfo(
                R.drawable.math_background,
                "自然数与整数： 定义和基本运算（加法、减法、乘法、除法）\n" +
                        "分数与小数： 转换方法和运算规则\n" +
                        "百分数： 基本概念与应用",
                "预习内容"
            ),
            YuxiInfo(
                R.drawable.math_background,
                "代数表达式的简化： 了解如何通过合并同类项和使用分配律简化表达式。\n" +
                        "几何图形的性质： 理解不同几何图形的基本性质和计算方法，如三角形的内角和、矩形的面积等。\n" +
                        "数据分析的基础： 学会从统计图表中提取信息，并计算基本的统计量。",
                "预习内容"
            ),
            YuxiInfo(
                R.drawable.math_background,
                "高级代数\n" +
                        "一元二次方程： 解法（因式分解法、求根公式）\n" +
                        "代数式的运算： 简化复杂的代数式\n" +
                        "2.2 函数\n" +
                        "函数的定义： 线性函数、二次函数的基本概念\n" +
                        "图像与应用： 函数图像的绘制及应用\n",
                "复习内容"
            )
        )
        recyclerView = binding.recyclerView
    }

    private fun adapterInit() {
        adapter = YuxiAdapter(list)
        recyclerView.adapter = adapter

        // 配置 ItemTouchHelper 并设置到 RecyclerView
        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.Callback() {
            override fun getMovementFlags(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder): Int {
                // 只允许左右滑动
                val swipeFlags = ItemTouchHelper.START or ItemTouchHelper.END
                return makeMovementFlags(0, swipeFlags)
            }

            override fun onMove(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean {
                // 禁用拖拽功能
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                // 移除当前 item
                adapter.removeItem(viewHolder.adapterPosition)
                // 通知 RecyclerView 数据变化
                adapter.notifyItemRemoved(viewHolder.adapterPosition)
                // 强制 RecyclerView 重新布局
                recyclerView.post {
                    recyclerView.layoutManager?.requestLayout()
                }

                // 检查是否为最后一张卡片
                if (adapter.itemCount == 0) {
                    // 如果是最后一张卡片，关闭 Fragment
                    closeFragment()
                }
            }

            override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
                super.clearView(recyclerView, viewHolder)
                // 处理滑动后的界面清理工作
                viewHolder.itemView.alpha = 1.0f // 恢复透明度
            }

            override fun onChildDraw(c: Canvas, recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, dX: Float, dY: Float, actionState: Int, isCurrentlyActive: Boolean) {
                val alpha = 1.0f - Math.abs(dX) / recyclerView.width
                viewHolder.itemView.alpha = alpha
                viewHolder.itemView.translationX = dX

                // 调用 super 以应用默认的滑动动画
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }

            override fun onChildDrawOver(c: Canvas, recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, dX: Float, dY: Float, actionState: Int, isCurrentlyActive: Boolean) {
                // 这里可以进行叠加效果的绘制
                super.onChildDrawOver(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }

            override fun getSwipeThreshold(viewHolder: RecyclerView.ViewHolder): Float {
                // 需要滑动 75% 的距离才能触发
                return 0.75f
            }

            override fun getSwipeEscapeVelocity(defaultValue: Float): Float {
                // 调整滑动速度，增加滑动敏感度
                return defaultValue * 1.5f
            }

            override fun getSwipeVelocityThreshold(defaultValue: Float): Float {
                // 调整滑动速度阈值
                return defaultValue * 1.5f
            }
        })
        itemTouchHelper.attachToRecyclerView(recyclerView)
        slideLayoutManager =
            CustomSlideLayoutManager(recyclerView, itemTouchHelper)
        recyclerView.layoutManager = slideLayoutManager
    }

    private fun closeFragment() {
        // 获取 FragmentManager 并移除当前 Fragment
        fragmentManager?.beginTransaction()?.remove(this)?.commit()
    }
}
