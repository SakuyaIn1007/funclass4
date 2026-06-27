package com.example.funclass2.utils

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
        initBarChart(listOf(4f,6f,8f,10f,4f,1f))
    }

    fun initBarChart(thisMonthToWeekFlowList: List<Float>) {
        val entries = ArrayList<BarEntry>()
        val xAxisTextList = ArrayList<String>()

        var maxDataUsage = 0f
        for (i in 0 until thisMonthToWeekFlowList.size) {
            entries.add(BarEntry(i.toFloat(), thisMonthToWeekFlowList.get(i)))
            xAxisTextList.add(getXAxisLabel(i))
            if(maxDataUsage<thisMonthToWeekFlowList.get(i)){
                maxDataUsage=thisMonthToWeekFlowList.get(i)
            }
        }

        // 设置每个柱子的颜色
        val colors = mutableListOf<Int>()
        for (i in 0 until thisMonthToWeekFlowList.size) {
            when (i) {
                0 -> colors.add(Color.parseColor("#ff8e9c"))
                1 -> colors.add(Color.parseColor("#ffd38c"))
                2 -> colors.add(Color.parseColor("#fff78b"))
                3 -> colors.add(Color.parseColor("#8ceaff"))
                4 -> colors.add(Color.parseColor("#c6ff8c"))
                5 -> colors.add(Color.parseColor("#47ee5c"))
                else -> colors.add(Color.parseColor("#000"))
            }
        }

        val dataSet = BarDataSet(entries, "流量消耗数")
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
                val numData = getNumData(maxDataUsage)
                axisMaximum = numData["num"]!!.toFloat()
                granularity = numData["size"]!!.toFloat()
//                setDrawGridLines(false)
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
            0 -> "<60"
            1 -> "60~69"
            2 -> "70~79"
            3 -> "80~89"
            4 -> "90~99"
            5 -> "100"
            else -> "无效分数"
        }
    }

    fun getNumData(i: Float): HashMap<String, Int> {
        val numMap = HashMap<String, Int>()
        when {
            i <= 50 -> {
                numMap["num"] = ((i.toInt()/5)+1)*5
                numMap["size"] = 1
            }
            else -> {
                numMap["num"] = ((i.toInt()/10)+1)*10
                numMap["size"] = 2
            }
        }
        return numMap
    }

}
