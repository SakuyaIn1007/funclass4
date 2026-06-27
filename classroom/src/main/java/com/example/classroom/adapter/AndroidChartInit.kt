package com.example.classroom.adapter

import android.graphics.Color
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter

class AndroidChartInit(
    private val barChart: BarChart
){
    init {
        // 使用固定的分数列表来初始化图表
        val thisMonthToWeekFlowList = listOf(66f, 75f, 88f, 93f, 84f, 73f,68f,76f,88f)
        initBarChart(thisMonthToWeekFlowList)
    }

    fun initBarChart(thisMonthToWeekFlowList: List<Float>) {
        val entries = ArrayList<BarEntry>()
        val xAxisTextList = ArrayList<String>()

        var maxDataUsage = 0f
        for (i in 0 until thisMonthToWeekFlowList.size) {
            entries.add(BarEntry(i.toFloat(), thisMonthToWeekFlowList[i]))
            xAxisTextList.add(getXAxisLabel(i))
            if(maxDataUsage < thisMonthToWeekFlowList[i]){
                maxDataUsage = thisMonthToWeekFlowList[i]
            }
        }

        // 设置每个柱子的颜色
        val colors = listOf(
//            Color.parseColor("#ff8e9c"),
//            Color.parseColor("#ffd38c"),
//            Color.parseColor("#fff78b"),
//            Color.parseColor("#8ceaff"),
//            Color.parseColor("#c6ff8c"),
//            Color.parseColor("#47ee5c"),
//            Color.parseColor("#ff8e2c"),
//            Color.parseColor("#ff8e9c"),
//            Color.parseColor("#ffd38c")

            Color.parseColor("#15bc84"),
            Color.parseColor("#007aff"),
            Color.parseColor("#f15640"),
            Color.parseColor("#ff9501"),
            Color.parseColor("#15bc84"),
            Color.parseColor("#007aff"),
            Color.parseColor("#f15640"),
            Color.parseColor("#ff9501"),
            Color.parseColor("#15bc84")
        // 可以根据需要增加更多的颜色
        )

        val dataSet = BarDataSet(entries, "分数")
        dataSet.colors = colors // 设置不同柱子的颜色
        dataSet.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                return "${value.toInt()}"
            }
        }

        val data = BarData(dataSet)
        data.barWidth = 0.5f

        with(barChart) {
            description.isEnabled = false
            legend.isEnabled = false
            xAxis.apply {
                granularity = 1F
                setLabelCount(xAxisTextList.size, false)
                position = XAxis.XAxisPosition.BOTTOM
                valueFormatter = IndexAxisValueFormatter(xAxisTextList)
                setDrawGridLines(false)
            }
            axisLeft.apply {
                axisMinimum = 0f
                axisMaximum = 100f
                granularity = 1f
                setValueFormatter(object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        return "${value.toInt()}"
                    }
                })
            }
            axisRight.isEnabled = false
            setTouchEnabled(false)
            this.data = data
            invalidate()
        }
    }

    private fun getXAxisLabel(index: Int): String {
        return when (index) {
            0 -> "9月1日"
            1 -> "9月8日"
            2 -> "9月15日"
            3 -> "9月22日"
            4 -> "9月29日"
            5 -> "10月5日"
            6 -> "10月12日"
            7 -> "10月17日"
            8 -> "今日"
            else -> "无效分数"
        }
    }
}

