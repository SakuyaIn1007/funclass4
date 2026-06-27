package org.jxxy.debug.Fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.jxxy.debug.R
import org.jxxy.debug.Adapter.HomeworkAdapter
import org.jxxy.debug.Entity.Homework
import org.jxxy.debug.databinding.BeforeClassBinding
import org.jxxy.debug.databinding.DuringClassBinding

class DuringClassHomeworkFragment : Fragment() {

    private var _binding: DuringClassBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = DuringClassBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 在你的 Fragment 中
        val homeworks = listOf(
            Homework(1, "数学作业", "完成第5章练习题", "2023-04-01"),
            Homework(2, "英语阅读", "阅读《哈利波特》第一章", "2023-04-02"),
            Homework(1, "数学作业", "完成第5章练习题", "2023-04-01"),
            Homework(2, "英语阅读", "阅读《哈利波特》第一章", "2023-04-02"),
            Homework(1, "数学作业", "完成第5章练习题", "2023-04-01"),
            Homework(2, "英语阅读", "阅读《哈利波特》第一章", "2023-04-02"),
            Homework(1, "数学作业", "完成第5章练习题", "2023-04-01"),
            Homework(2, "英语阅读", "阅读《哈利波特》第一章", "2023-04-02")
        )

        val homeworkAdapter = HomeworkAdapter(homeworks)

        with(binding) {
            view.findViewById<RecyclerView>(R.id.homework_listz).apply {
                layoutManager = LinearLayoutManager(context)
                adapter = homeworkAdapter
            }

            view.findViewById<Button>(R.id.save_buttonz).setOnClickListener {
                // 处理提交作业的逻辑
                Toast.makeText(context, "已经提交给老师", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}