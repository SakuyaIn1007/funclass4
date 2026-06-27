package com.example.classroom.activity

import android.graphics.Color
import android.os.Bundle
import androidx.core.content.ContextCompat
import com.example.classroom.R
import com.example.classroom.adapter.AndroidChartInit
import com.example.classroom.databinding.ActivityNewClassResultBinding
import com.github.mikephil.charting.charts.RadarChart
import com.github.mikephil.charting.data.RadarData
import com.github.mikephil.charting.data.RadarDataSet
import com.github.mikephil.charting.data.RadarEntry

class New_ClassResultActivity : BaseActivity() {
    private lateinit var binding: ActivityNewClassResultBinding
    private var realName: String? = null

    private lateinit var chart: RadarChart
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityNewClassResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        realName=intent.getStringExtra("realname")
        binding.tvName.text=realName

        binding.backup.setOnClickListener { finish() }

        AndroidChartInit(binding.barchart)

        chart = findViewById(R.id.chart1)
//        chart.setBackgroundColor(Color.rgb(60, 65, 82))
        chart.setBackgroundColor(Color.TRANSPARENT) // 设置背景为透明


        chart.description.isEnabled = false

        chart.webLineWidth = 1f
        chart.webColor = Color.LTGRAY
        chart.webLineWidthInner = 1f
        chart.webColorInner = Color.LTGRAY
        chart.webAlpha = 100

        setData()

        chart.animateXY(1400, 1400)

        val xAxis = chart.xAxis
        xAxis.textSize = 9f
        xAxis.yOffset = 0f
        xAxis.xOffset = 0f
        xAxis.valueFormatter = object : com.github.mikephil.charting.formatter.ValueFormatter() {
            private val labels = arrayOf("活跃度", "签到分", "正确率", "完成度", "专注度")
            override fun getFormattedValue(value: Float): String {
                return labels[value.toInt() % labels.size]
            }
        }
        xAxis.textColor = Color.BLACK

        val yAxis = chart.yAxis
        yAxis.setLabelCount(5, false)
        yAxis.textSize = 9f
        yAxis.axisMinimum = 0f
        yAxis.axisMaximum = 100f // 假设满分是100分
        yAxis.setDrawLabels(false)

        val legend = chart.legend
        legend.isEnabled = false // 隐藏图例
    }

    private fun setData() {
        val maxScore = 100f
        val reducedScore = 80f // 笔满分少一档次

        val entries = listOf(
            RadarEntry(reducedScore), // 活跃度
            RadarEntry(100f), // 签到分
            RadarEntry(reducedScore), // 正确率
            RadarEntry(100f), // 完成度
            RadarEntry(70f)  // 专注度
        )

        val dataSet = RadarDataSet(entries, "成绩")
        dataSet.color = Color.rgb(121, 162, 175)
        dataSet.fillColor = ContextCompat.getColor(this, R.color.r1)
        dataSet.setDrawFilled(true)
        dataSet.fillAlpha = 180
        dataSet.lineWidth = 2f
        dataSet.isDrawHighlightCircleEnabled = true
        dataSet.setDrawHighlightIndicators(false)

        val radarData = RadarData(dataSet)
        radarData.setDrawValues(false)
        radarData.setValueTextColor(Color.WHITE)

        chart.data = radarData
        chart.invalidate()
    }
}