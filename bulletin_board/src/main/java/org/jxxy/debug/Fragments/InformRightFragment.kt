package org.jxxy.debug.Fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import org.jxxy.debug.Entity.Notice
import org.jxxy.debug.R
import org.jxxy.debug.databinding.FragmentInfomRightBinding
import java.text.SimpleDateFormat
import java.util.Locale

class InformRightFragment : Fragment() {
    private var _binding: FragmentInfomRightBinding? = null
    private val binding get() = _binding!!
    private val dateFormat = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())
    private lateinit var titleTextView :TextView
    private lateinit var content:TextView
    private lateinit var teacherTextView :TextView
    private lateinit var contentTextView :TextView
    private lateinit var publishTimeTextView : TextView

    // 新增的Notice属性，用于保存传递的信息
    private var information: Notice? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment using View Binding
        _binding = FragmentInfomRightBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // 初始化UI视图
        binding.apply {
            titleTextView = textView18t
            contentTextView = textView15t
            teacherTextView = textView14t
            publishTimeTextView = textView16t
            content = contentTv
        }

        // 更新UI，如果有信息的话
        information?.let {
            updateUI(it)
        }
    }

    fun updateUI(information: Notice) {
        // 更新UI
        binding.apply {
            contentTv.text="内容:"
            wrong.text=""
            titleTextView.text = information.noticeType
            teacherTextView.text = "${information.teacherName}"
            contentTextView.text = information.message
            publishTimeTextView.text = "${dateFormat.format(information.startTime)}"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
