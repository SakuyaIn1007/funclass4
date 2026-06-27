package org.jxxy.debug.Fragment

import ExamQuestionAdapter
import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.jxxy.debug.Entity.Question
import org.jxxy.debug.R

class ExamFragment : Fragment() {

    private lateinit var adapter: ExamQuestionAdapter
    private lateinit var spinner: Spinner
    private val questionsBySubject: Map<String, List<Question>> = mapOf(
        "语文" to listOf(
            Question("床前明月光的下一句是什么?", listOf("银河倾泻入梦魂", "思绪如泉涌心间", "穿越千山万水间", "疑是地上霜")),
            Question("静夜思的作者是谁?", listOf("杜甫", "李白", "王维", "白居易")),
            Question("春江潮水连海平的下一句是什么?", listOf("海上明月共潮生", "月涌大江流", "江天一色无纤尘", "何处春江无月明")),
            Question("登鹳雀楼的作者是谁?", listOf("王之涣", "王维", "杜甫", "李白")),
            Question("欲穷千里目的下一句是什么?", listOf("更上一层楼", "举头望明月", "低头思故乡", "黄河远上白云间")),
            Question("春眠不觉晓的下一句是什么?", listOf("处处闻啼鸟", "夜来风雨声", "花落知多少", "月出惊山鸟")),
            Question("山重水复疑无路的下一句是什么?", listOf("柳暗花明又一村", "春江潮水连海平", "月涌大江流", "海上明月共潮生")),
            Question("问君能有几多愁的下一句是什么?", listOf("恰似一江春水向东流", "不知乘月几人归", "落花时节又逢君", "春风不度玉门关")),
            Question("独在异乡为异客的下一句是什么?", listOf("每逢佳节倍思亲", "遥知兄弟登高处", "遍插茱萸少一人", "春风得意马蹄疾")),
            Question("飞流直下三千尺的下一句是什么?", listOf("疑是银河落九天", "桃花潭水深千尺", "不及汪伦送我情", "两岸猿声啼不住"))
        ),
        "数学" to listOf(
            Question("2 + 3 * 2 = ?", listOf("5", "8", "10", "12")),
            Question("The area of a circle with radius r is given by which formula?", listOf("πr^2", "2πr", "πd", "r^2")),
            Question("If x = 3 and y = -2, what is the value of x^2 + y^2?", listOf("5", "10", "13", "15")),
            Question("What is the slope of a line that passes through the points (1, 2) and (3, 6)?", listOf("1", "2", "3", "4")),
            Question("Solve for x: 2x + 3 = 7", listOf("1", "2", "3", "4")),
            Question("What is the volume of a cube with side length 4 units?", listOf("16", "32", "48", "64")),
            Question("What is the Pythagorean theorem?", listOf("a^2 + b^2 = c^2", "a^2 - b^2 = c^2", "a^2 * b^2 = c^2", "a^2 / b^2 = c^2")),
            Question("If a rectangle has a length of 8 units and a width of 5 units, what is its perimeter?", listOf("13", "26", "40", "60")),
            Question("What is the square root of 16?", listOf("2", "3", "4", "5")),
            Question("Solve for x in the equation 3x - 5 = 10.", listOf("3", "4", "5", "6"))
        ),
        "英语" to listOf(
            Question("Which word means 'to make something smaller'?", listOf("enlarge", "reduce", "increase", "expand")),
            Question("What is the past tense of 'go'?", listOf("goes", "gone", "went", "going")),
            Question("Choose the correct comparative form of 'good'.", listOf("best", "better", "gooder", "more good")),
            Question("Which sentence uses correct subject-verb agreement?", listOf("She like apples.", "She likes apples.", "They like apple.", "He like the book.")),
            Question("What does 'eloquent' mean?", listOf("Quiet", "Loud", "Clear and persuasive", "Confused")),
            Question("Which word is an antonym of 'happy'?", listOf("Sad", "Joyful", "Excited", "Pleased")),
            Question("What is the plural of 'child'?", listOf("childs", "children", "childes", "children")),
            Question("Which sentence demonstrates correct use of punctuation?", listOf("He said, I am hungry.", "He said I am hungry.", "He said, \"I am hungry.\"", "He said I am hungry.")),
            Question("What is the superlative form of 'bad'?", listOf("worse", "worst", "badder", "baddest")),
            Question("Which sentence correctly uses a preposition?", listOf("The book is on the table.", "The book is at the table.", "The book is of the table.", "The book is for the table."))
        )
    )

    @SuppressLint("MissingInflatedId")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.exam_interface, container, false)
        // 创建一个OnClickListener的匿名内部类实例
        val clickListener = object : ExamQuestionAdapter.OnClickListener {
            override fun onClick(question: Question) {
                // 在这里处理点击事件，例如：
                Toast.makeText(requireContext(), "Clicked: ${question.text}", Toast.LENGTH_SHORT).show()
            }
        }

        spinner = view.findViewById(R.id.spinner_subjects)
        // 设置Spinner的适配器
        spinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            listOf("语文", "数学", "英语")
        ).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        // 设置Spinner的监听器
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View, position: Int, id: Long) {
                // 当Spinner的选择项改变时，更新数据源
                val selectedSubject = parent.getItemAtPosition(position).toString()
                val newQuestions = questionsBySubject[selectedSubject] ?: emptyList()
                adapter.submitList(newQuestions)
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
        // 初始化数据源和设置RecyclerView
        val recyclerView = view.findViewById<RecyclerView>(R.id.recycler_view_questions)
        recyclerView.layoutManager = LinearLayoutManager(context)
        adapter = ExamQuestionAdapter(clickListener) // 传递OnClickListener实例
        recyclerView.adapter = adapter
        return view
    }
}