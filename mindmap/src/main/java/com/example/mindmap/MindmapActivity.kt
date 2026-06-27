package com.example.mindmap

import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicBlur
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.example.mindmap.databinding.ActivityMimdmapBinding
import com.example.swdtt.KnowledgeItem
import jp.wasabeef.glide.transformations.BlurTransformation
import jp.wasabeef.glide.transformations.RoundedCornersTransformation
import java.net.URLEncoder

class MindmapActivity : BaseActivity(), MapAdapter.OnItemClickListener {

    private lateinit var binding: ActivityMimdmapBinding

    private var isFullscreen = false

    private var selectedGraph = 0

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        binding = ActivityMimdmapBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val knowledgeItems = arrayListOf(
            KnowledgeItem("思维导图1", "about:blank")
            // 可以在这里添加更多项
        )

        val adapter = MapAdapter(knowledgeItems, this)
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter



        val webView = findViewById<WebView>(R.id.webView)



        webView.webViewClient = WebViewClient() // Optional: handle URL loading in WebView

        webView.settings.apply {
            javaScriptEnabled = true
            builtInZoomControls = true // 启用缩放控件
            displayZoomControls = false // 隐藏缩放控件（如果需要）
            loadWithOverviewMode = true // 全屏显示内容
            useWideViewPort = true // 启用广泛视图端口，图像宽度与WebView宽度匹配
        }

        val dotCode0="digraph G {\n" +
                "    rankdir=LR;\n" +
                "    node [shape=box, style=rounded, fontname=\"微软雅黑\", fontsize=12];\n" +
                "\n" +
                "    阅读理解 [label=\"阅读理解\", shape=ellipse, style=filled, fillcolor=\"#FFDDDD\"];\n" +
                "    \n" +
                "    理解文章内容 [label=\"理解文章内容\"];\n" +
                "    提取关键信息 [label=\"提取关键信息\"];\n" +
                "    分析文章结构 [label=\"分析文章结构\"];\n" +
                "    提高阅读技巧 [label=\"提高阅读技巧\"];\n" +
                "\n" +
                "    阅读理解 -> 理解文章内容;\n" +
                "    阅读理解 -> 提取关键信息;\n" +
                "    阅读理解 -> 分析文章结构;\n" +
                "    阅读理解 -> 提高阅读技巧;\n" +
                "\n" +
                "    理解文章内容 -> 词汇理解 [label=\"词汇理解\"];\n" +
                "    理解文章内容 -> 句子理解 [label=\"句子理解\"];\n" +
                "    理解文章内容 -> 段落理解 [label=\"段落理解\"];\n" +
                "    词汇理解 -> 词义 [label=\"词义\"];\n" +
                "    词汇理解 -> 词语搭配 [label=\"词语搭配\"];\n" +
                "    句子理解 -> 句意 [label=\"句意\"];\n" +
                "    句子理解 -> 句型分析 [label=\"句型分析\"];\n" +
                "    段落理解 -> 段落主旨 [label=\"段落主旨\"];\n" +
                "    段落理解 -> 段落细节 [label=\"段落细节\"];\n" +
                "\n" +
                "    提取关键信息 -> 主要观点 [label=\"主要观点\"];\n" +
                "    提取关键信息 -> 重要细节 [label=\"重要细节\"];\n" +
                "    主要观点 -> 文章中心思想 [label=\"文章中心思想\"];\n" +
                "    重要细节 -> 支持性细节 [label=\"支持性细节\"];\n" +
                "\n" +
                "    分析文章结构 -> 文章开头 [label=\"文章开头\"];\n" +
                "    分析文章结构 -> 文章主体 [label=\"文章主体\"];\n" +
                "    分析文章结构 -> 文章结尾 [label=\"文章结尾\"];\n" +
                "    文章开头 -> 背景介绍 [label=\"背景介绍\"];\n" +
                "    文章主体 -> 主要内容 [label=\"主要内容\"];\n" +
                "    文章结尾 -> 总结 [label=\"总结\"];\n" +
                "    文章结尾 -> 感想 [label=\"感想\"];\n" +
                "\n" +
                "    提高阅读技巧 -> 阅读速度 [label=\"阅读速度\"];\n" +
                "    提高阅读技巧 -> 阅读理解力 [label=\"阅读理解力\"];\n" +
                "    提高阅读技巧 -> 记笔记 [label=\"记笔记\"];\n" +
                "    阅读速度 -> 速读练习 [label=\"速读练习\"];\n" +
                "    阅读理解力 -> 提问和回答 [label=\"提问和回答\"];\n" +
                "    阅读理解力 -> 思维导图 [label=\"思维导图\"];\n" +
                "    记笔记 -> 关键词记录 [label=\"关键词记录\"];\n" +
                "    记笔记 -> 段落总结 [label=\"段落总结\"];\n" +
                "}\n"

        val dotCode1="digraph G {\n" +
                "    rankdir=LR;\n" +
                "    node [shape=box, style=rounded, fontname=\"微软雅黑\", fontsize=12];\n" +
                "\n" +
                "    学习数学方程 [label=\"学习数学方程\", shape=ellipse, style=filled, fillcolor=\"#FFDDDD\"];\n" +
                "    \n" +
                "    了解方程 [label=\"了解方程的基本概念\"];\n" +
                "    基本符号 [label=\"方程中的基本符号\"];\n" +
                "    解方程 [label=\"如何解方程\"];\n" +
                "    应用方程 [label=\"方程的实际应用\"];\n" +
                "\n" +
                "    学习数学方程 -> 了解方程;\n" +
                "    学习数学方程 -> 基本符号;\n" +
                "    学习数学方程 -> 解方程;\n" +
                "    学习数学方程 -> 应用方程;\n" +
                "\n" +
                "    了解方程 -> 方程的定义 [label=\"方程的定义\"];\n" +
                "    了解方程 -> 方程的种类 [label=\"方程的种类\"];\n" +
                "    方程的定义 -> 一次方程 [label=\"一次方程\"];\n" +
                "    方程的定义 -> 二次方程 [label=\"二次方程\"];\n" +
                "    方程的种类 -> 线性方程 [label=\"线性方程\"];\n" +
                "    方程的种类 -> 非线性方程 [label=\"非线性方程\"];\n" +
                "\n" +
                "    基本符号 -> 变量 [label=\"变量\"];\n" +
                "    基本符号 -> 常数 [label=\"常数\"];\n" +
                "    基本符号 -> 运算符 [label=\"运算符\"];\n" +
                "    \n" +
                "    解方程 -> 代数方法 [label=\"代数方法\"];\n" +
                "    解方程 -> 图解方法 [label=\"图解方法\"];\n" +
                "    代数方法 -> 移项法 [label=\"移项法\"];\n" +
                "    代数方法 -> 合并同类项 [label=\"合并同类项\"];\n" +
                "    图解方法 -> 坐标系 [label=\"坐标系\"];\n" +
                "    图解方法 -> 曲线 [label=\"曲线\"];\n" +
                "\n" +
                "    应用方程 -> 生活中的方程 [label=\"生活中的方程\"];\n" +
                "    应用方程 -> 数学问题 [label=\"数学问题\"];\n" +
                "    生活中的方程 -> 购物问题 [label=\"购物问题\"];\n" +
                "    生活中的方程 -> 路程问题 [label=\"路程问题\"];\n" +
                "    数学问题 -> 竞赛题 [label=\"竞赛题\"];\n" +
                "    数学问题 -> 实验题 [label=\"实验题\"];\n" +
                "}\n"


        val dotCode2="digraph G {\n" +
                "    rankdir=LR;\n" +
                "    node [shape=box, style=rounded, fontname=\"微软雅黑\", fontsize=12];\n" +
                "\n" +
                "    写好英语作文 [label=\"写好英语作文\", shape=ellipse, style=filled, fillcolor=\"#FFDDDD\"];\n" +
                "    \n" +
                "    基本结构 [label=\"基本结构\"];\n" +
                "    语法和词汇 [label=\"语法和词汇\"];\n" +
                "    练习和反馈 [label=\"练习和反馈\"];\n" +
                "    阅读和模仿 [label=\"阅读和模仿\"];\n" +
                "\n" +
                "    写好英语作文 -> 基本结构;\n" +
                "    写好英语作文 -> 语法和词汇;\n" +
                "    写好英语作文 -> 练习和反馈;\n" +
                "    写好英语作文 -> 阅读和模仿;\n" +
                "\n" +
                "    基本结构 -> 引言 [label=\"引言\"];\n" +
                "    基本结构 -> 主体 [label=\"主体\"];\n" +
                "    基本结构 -> 结尾 [label=\"结尾\"];\n" +
                "    引言 -> 吸引读者 [label=\"吸引读者\"];\n" +
                "    主体 -> 观点1 [label=\"观点1\"];\n" +
                "    主体 -> 观点2 [label=\"观点2\"];\n" +
                "    主体 -> 观点3 [label=\"观点3\"];\n" +
                "    结尾 -> 总结观点 [label=\"总结观点\"];\n" +
                "    结尾 -> 呼吁行动 [label=\"呼吁行动\"];\n" +
                "\n" +
                "    语法和词汇 -> 语法 [label=\"语法\"];\n" +
                "    语法和词汇 -> 词汇 [label=\"词汇\"];\n" +
                "    语法 -> 时态 [label=\"时态\"];\n" +
                "    语法 -> 句型 [label=\"句型\"];\n" +
                "    词汇 -> 主题词汇 [label=\"主题词汇\"];\n" +
                "    词汇 -> 常用短语 [label=\"常用短语\"];\n" +
                "\n" +
                "    练习和反馈 -> 写作练习 [label=\"写作练习\"];\n" +
                "    练习和反馈 -> 老师反馈 [label=\"老师反馈\"];\n" +
                "    写作练习 -> 自由写作 [label=\"自由写作\"];\n" +
                "    写作练习 -> 定题作文 [label=\"定题作文\"];\n" +
                "    老师反馈 -> 修改建议 [label=\"修改建议\"];\n" +
                "    老师反馈 -> 提高技巧 [label=\"提高技巧\"];\n" +
                "\n" +
                "    阅读和模仿 -> 阅读优秀作文 [label=\"阅读优秀作文\"];\n" +
                "    阅读和模仿 -> 模仿练习 [label=\"模仿练习\"];\n" +
                "    阅读优秀作文 -> 观察结构 [label=\"观察结构\"];\n" +
                "    阅读优秀作文 -> 学习表达 [label=\"学习表达\"];\n" +
                "    模仿练习 -> 模仿写作 [label=\"模仿写作\"];\n" +
                "    模仿练习 -> 创作风格 [label=\"创作风格\"];\n" +
                "}"

        val dotCode3="digraph G {\n" +
                "    node [shape=ellipse, style=filled, fillcolor=\"#FFDDDD\", fontname=\"Comic Sans MS\", fontsize=14, color=\"#FFAAAA\", fontcolor=\"#333333\"];\n" +
                "    edge [color=\"#FFAAAA\", fontcolor=\"#333333\"];\n" +
                "\n" +
                "    // 定义中心节点\n" +
                "    学习Python [label=\"如何学习Python\" shape=rect style=filled fillcolor=\"#FFFF99\" fontcolor=\"#000000\"];\n" +
                "\n" +
                "    // 定义子节点\n" +
                "    基础语法 [label=\"基础语法\"];\n" +
                "    数据类型 [label=\"数据类型\"];\n" +
                "    控制结构 [label=\"控制结构\"];\n" +
                "    函数与模块 [label=\"函数与模块\"];\n" +
                "    面向对象 [label=\"面向对象\"];\n" +
                "    实践项目 [label=\"实践项目\"];\n" +
                "    代码调试 [label=\"代码调试\"];\n" +
                "    学习资源 [label=\"学习资源\"];\n" +
                "\n" +
                "    // 从中心节点扩展\n" +
                "    学习Python -> 基础语法;\n" +
                "    学习Python -> 数据类型;\n" +
                "    学习Python -> 控制结构;\n" +
                "    学习Python -> 函数与模块;\n" +
                "    学习Python -> 面向对象;\n" +
                "    学习Python -> 实践项目;\n" +
                "    学习Python -> 代码调试;\n" +
                "    学习Python -> 学习资源;\n" +
                "\n" +
                "    // 进一步扩展子节点\n" +
                "    基础语法 -> 变量 [label=\"变量\"];\n" +
                "    基础语法 -> 数据结构 [label=\"数据结构\"];\n" +
                "    数据结构 -> 列表 [label=\"列表\"];\n" +
                "    数据结构 -> 字典 [label=\"字典\"];\n" +
                "    数据结构 -> 元组 [label=\"元组\"];\n" +
                "    数据结构 -> 集合 [label=\"集合\"];\n" +
                "\n" +
                "    控制结构 -> 条件判断 [label=\"条件判断\"];\n" +
                "    条件判断 -> if语句 [label=\"if语句\"];\n" +
                "    条件判断 -> elif语句 [label=\"elif语句\"];\n" +
                "    条件判断 -> else语句 [label=\"else语句\"];\n" +
                "\n" +
                "    控制结构 -> 循环 [label=\"循环\"];\n" +
                "    循环 -> for循环 [label=\"for循环\"];\n" +
                "    循环 -> while循环 [label=\"while循环\"];\n" +
                "\n" +
                "    函数与模块 -> 定义函数 [label=\"定义函数\"];\n" +
                "    定义函数 -> 参数 [label=\"参数\"];\n" +
                "    定义函数 -> 返回值 [label=\"返回值\"];\n" +
                "\n" +
                "    函数与模块 -> 导入模块 [label=\"导入模块\"];\n" +
                "    导入模块 -> 标准库 [label=\"标准库\"];\n" +
                "    导入模块 -> 第三方库 [label=\"第三方库\"];\n" +
                "\n" +
                "    面向对象 -> 类 [label=\"类\"];\n" +
                "    类 -> 对象 [label=\"对象\"];\n" +
                "    类 -> 继承 [label=\"继承\"];\n" +
                "    继承 -> 方法重写 [label=\"方法重写\"];\n" +
                "\n" +
                "    实践项目 -> 小项目 [label=\"小项目\"];\n" +
                "    小项目 -> 编写代码 [label=\"编写代码\"];\n" +
                "    编写代码 -> 测试 [label=\"测试\"];\n" +
                "    测试 -> 调试 [label=\"调试\"];\n" +
                "\n" +
                "    代码调试 -> 错误排查 [label=\"错误排查\"];\n" +
                "    错误排查 -> print调试 [label=\"print调试\"];\n" +
                "    错误排查 -> 使用调试工具 [label=\"使用调试工具\"];\n" +
                "\n" +
                "    学习资源 -> 书籍 [label=\"书籍\"];\n" +
                "    学习资源 -> 在线课程 [label=\"在线课程\"];\n" +
                "    学习资源 -> 视频教程 [label=\"视频教程\"];\n" +
                "    学习资源 -> 编程社区 [label=\"编程社区\"];\n" +
                "\n" +
                "    // 设置边界调整\n" +
                "    rankdir=LR;\n" +
                "    ranksep=1.5;\n" +
                "    nodesep=0.75;\n" +
                "}\n"



        binding.add.setOnClickListener{
            knowledgeItems.add(KnowledgeItem("新的思维导图",""));
            adapter.notifyDataSetChanged()
            webView.loadUrl("about:blank")
            selectedGraph= knowledgeItems.size - 1
        }


        binding.fullscreenButton.setOnClickListener{
            toggleFullscreen();
            if(isFullscreen){
                binding.inputcard.visibility=View.GONE
            }
            if(!isFullscreen){
                binding.inputcard.visibility=View.VISIBLE
            }
        }

        binding.exit.setOnClickListener{
            finish()
        }


        binding.creatBtn.setOnClickListener{
            var nowText = binding.inputtext.text
            if(nowText.contains("语文")){
                knowledgeItems[selectedGraph].url=getChartUrl(dotCode0)
            } else if(nowText.contains("数学")){
                knowledgeItems[selectedGraph].url=getChartUrl(dotCode1)
            } else if(nowText.contains("英语")){
                knowledgeItems[selectedGraph].url=getChartUrl(dotCode2)
            } else{
                knowledgeItems[selectedGraph].url=getChartUrl(dotCode3)
            }
            webView.loadUrl(knowledgeItems[selectedGraph].url)
        }


        Glide.with(this)
            .load(R.drawable.bb)  // 替换为你的图片资源
            .apply(RequestOptions.bitmapTransform(RoundedCornersTransformation(30, 0)))
            .into(binding.fullscreenButton2)

    }

    override fun onItemClick(item: KnowledgeItem) {
        // 处理点击事件，例如显示 Toast、启动新 Activity 等
        binding.webView.loadUrl(item.url)
        println(item.name)
    }


    private fun toggleFullscreen() {
        val constraintSet = ConstraintSet()
        constraintSet.clone(binding.constraintLayout) // 克隆当前布局

        if (isFullscreen) {
            // 退出全屏
            constraintSet.clear(R.id.webView, ConstraintSet.START)
            constraintSet.connect(R.id.webView, ConstraintSet.START, R.id.sidePanel, ConstraintSet.END)
            constraintSet.connect(R.id.webView, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END)
            constraintSet.constrainWidth(R.id.webView, 0)

            // 动画：将 sidePanel 滑回视图
            binding.sidePanel.visibility = View.VISIBLE
            val anim = ObjectAnimator.ofFloat(binding.sidePanel, "translationX", -binding.sidePanel.width.toFloat(), 0f)
            anim.duration = 100 // 动画持续时间
            anim.start()

            binding.fullscreenButton.setImageResource(R.drawable.full)
            isFullscreen = false
        } else {
            // 进入全屏
            constraintSet.clear(R.id.webView, ConstraintSet.START)
            constraintSet.connect(R.id.webView, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START)
            constraintSet.connect(R.id.webView, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END)
            constraintSet.constrainWidth(R.id.webView, ConstraintLayout.LayoutParams.MATCH_PARENT)

            // 动画：将 sidePanel 向左滑出去
            val anim = ObjectAnimator.ofFloat(binding.sidePanel, "translationX", 0f, -binding.sidePanel.width.toFloat())
            anim.duration = 100 // 动画持续时间
            anim.start()

            binding.fullscreenButton.setImageResource(R.drawable.cfull)
            isFullscreen = true
        }

        // 应用约束修改
        constraintSet.applyTo(binding.constraintLayout)
    }




    fun getChartUrl(dotCode: String): String {
        val encodedDotCode = URLEncoder.encode(dotCode, "UTF-8")
        return "https://quickchart.io/graphviz?graph=$encodedDotCode"
    }


}