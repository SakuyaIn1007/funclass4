package org.jxxy.debug.Fragment

import QuAdapter
import android.R
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import org.jxxy.debug.Entity.CuoTiEntity
import org.jxxy.debug.databinding.CuotifragmentBinding

class WrongQuestionsFragment : Fragment() {

    private var _binding: CuotifragmentBinding? = null
    private val binding get() = _binding!!

    private lateinit var quAdapter: QuAdapter

    private val allQuestions: List<CuoTiEntity> by lazy {
        // 初始化所有问题列表
        listOf(
            CuoTiEntity("1", "你叫什么名字?", "电话", "大", "你很笨"),
            CuoTiEntity("1", "你叫什么名字? ", "打哇打", "我没名字", "你很笨"),
            CuoTiEntity("2", "1+1? ", "2", "3", "你很笨"),
            CuoTiEntity("3", "whats your name ? ", "qks", "ksq", "你很笨"),
            CuoTiEntity("1", "你叫什么名字? ", "大哇", "何提供", "你很笨"),
            CuoTiEntity("2", "1+1? ", "2", "3", "你很笨"),
            CuoTiEntity("3", "whats your name ? ", "qks", "ksq", "你很笨"),
            CuoTiEntity("1", "1+1? ", "4", "5", "你很笨"),
            CuoTiEntity("2", "你几年级? ", "二年级", "三年级", "你很笨"),
            CuoTiEntity("3", "whats your name ? ", "qks", "ksq", "你很笨"),
            CuoTiEntity("1", "1+1? ", "2", "3", "你很笨"),
            CuoTiEntity("2", "你几年级? ", "二年级", "三年级", "你很笨"),
            CuoTiEntity("3", "whats your name ? ", "qks", "ksq", "你很笨")
        )
    }
    private val questionsBySubject: Map<String, List<CuoTiEntity>> by lazy {
        // 初始化按科目分类的问题列表
        mapOf(
            "Chinese" to allQuestions.filter { it.quType == "1" },
            "Math" to allQuestions.filter { it.quType == "2" },
            "English" to allQuestions.filter { it.quType == "3" }
        )
    }

    private fun updateQuestionsList(subjectPosition: Int) {
        val newQuestions = when (subjectPosition) {
            0 -> allQuestions
            1 -> questionsBySubject["Chinese"] ?: emptyList()
            2 -> questionsBySubject["Math"] ?: emptyList()
            3 -> questionsBySubject["English"] ?: emptyList()
            else -> emptyList()
        }
        quAdapter.submitList(newQuestions)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = CuotifragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val wrongQuestionsList = binding.wrongQuestionsList

        wrongQuestionsList.layoutManager = LinearLayoutManager(context)
        quAdapter = QuAdapter()
        wrongQuestionsList.adapter = quAdapter



        var spinner: Spinner = binding.spinner
        // 准备数据源
        val subjects = arrayOf("全部", "语文", "数学", "英语")
// 创建Adapter
        val adapterSubjects = ArrayAdapter(requireContext(), R.layout.simple_spinner_item, subjects)
        adapterSubjects.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        // 设置Adapter到Spinner
        spinner.adapter = adapterSubjects

        // 设置Spinner的监听器
        binding.spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View, position: Int, id: Long) {
                // 当Spinner的选择项改变时，更新数据源
                updateQuestionsList(position)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
        updateQuestionsList(0) // 默认加载第一个主题的数据
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
