package com.example.testwork.fragments

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.RadioButton
import androidx.core.content.ContextCompat
import androidx.core.view.children
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.testwork.AnswerActivity
import com.example.testwork.ExamActivity
import com.example.testwork.adapters.ImgAddAdapter
import com.example.testwork.databinding.FragmentQuestionBinding
import com.example.testwork.pojo.QuestionFormatted

class QuestionFragment : Fragment() {

    private var _binding: FragmentQuestionBinding? = null
    private val binding get() = _binding!!
    private var question: QuestionFormatted? = null
    private var position: Int = 0
    private val PICK_IMAGE_REQUEST = 1
    private lateinit var adapter: ImgAddAdapter

    companion object {
        private const val ARG_QUESTION = "arg_question"
        private const val ARG_POSITION = "arg_position"
        private lateinit var answersList: MutableList<MutableList<Int>>

        fun newInstance(question: QuestionFormatted, position: Int): QuestionFragment {
            val fragment = QuestionFragment()
            val args = Bundle().apply {
                putParcelable(ARG_QUESTION, question)
                putInt(ARG_POSITION, position)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            question = it.getParcelable(ARG_QUESTION)
            position = it.getInt(ARG_POSITION)
        }

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentQuestionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentQuestionBinding.bind(view)

        // 获取问题的 showType 和 chooses
        val showType = question?.showType
        val chooses = question?.chooses

        // 设置问题内容
        binding.textViewQuestion.text = question?.content
        if (question?.questionImg != null) {
            binding.questionImg.setImageResource(question?.questionImg!!)
        }

        // 处理单选和多选
        if (showType == 1) {
            // 显示单选题的容器
            binding.radioGroupOptions.visibility = View.VISIBLE
            binding.constraintLayoutCheckBoxOptions.visibility = View.GONE
            binding.TFradioGroupOptions.visibility = View.GONE
            binding.shortAnswerView.visibility = View.GONE

            // 设置单选题选项
            chooses?.let { choices ->
                for (i in 0 until binding.radioGroupOptions.childCount) {
                    val radioButton = binding.radioGroupOptions.getChildAt(i) as RadioButton
                    if (i < choices.size) {
                        radioButton.text = choices[i]
                        radioButton.visibility = View.VISIBLE
                    } else {
                        radioButton.visibility = View.GONE
                    }
                }
            }

            // 监听单选题选项变化，更新回答状态
            binding.radioGroupOptions.setOnCheckedChangeListener { _, _ ->
                question?.questionId?.let { id ->
                    (activity as? AnswerActivity)?.setAnswered(id)
                    (activity as? ExamActivity)?.setAnswered(id)
                }
            }
        } else if (showType == 2) {
            // 显示多选题的容器
            binding.radioGroupOptions.visibility = View.GONE
            binding.constraintLayoutCheckBoxOptions.visibility = View.VISIBLE
            binding.TFradioGroupOptions.visibility = View.GONE
            binding.shortAnswerView.visibility = View.GONE

            // 设置多选题选项
            chooses?.let { choices ->
                for (i in 0 until binding.constraintLayoutCheckBoxOptions.childCount) {
                    val checkBox = binding.constraintLayoutCheckBoxOptions.getChildAt(i) as CheckBox
                    if (i < choices.size) {
                        checkBox.text = choices[i]
                        checkBox.visibility = View.VISIBLE
                    } else {
                        checkBox.visibility = View.GONE
                    }
                }
            }

            // 监听多选题选项变化，更新回答状态
            binding.constraintLayoutCheckBoxOptions.children.forEach { view ->
                if (view is CheckBox) {
                    view.setOnCheckedChangeListener { _, _ ->
                        question?.questionId?.let { id ->
                            (activity as? AnswerActivity)?.setAnswered(id)
                            (activity as? ExamActivity)?.setAnswered(id)
                        }
                    }
                }
            }
        } else if (showType == 3) {
            binding.radioGroupOptions.visibility = View.GONE
            binding.constraintLayoutCheckBoxOptions.visibility = View.GONE
            binding.TFradioGroupOptions.visibility = View.VISIBLE
            binding.shortAnswerView.visibility = View.GONE

            chooses?.let { chooses ->
                for (i in 0 until binding.TFradioGroupOptions.childCount) {
                    val radioButton = binding.TFradioGroupOptions.getChildAt(i) as RadioButton
                    if (i < chooses.size) {
                        radioButton.text = chooses[i]
                        radioButton.visibility = View.VISIBLE
                    } else {
                        radioButton.visibility = View.GONE
                    }
                }
            }

            binding.TFradioGroupOptions.setOnCheckedChangeListener { _, _ ->
                question?.questionId?.let { id ->
                    (activity as? AnswerActivity)?.setAnswered(id)
                    (activity as? ExamActivity)?.setAnswered(id)
                }
            }
        } else if (showType == 4) {
            //简答题
            binding.radioGroupOptions.visibility = View.GONE
            binding.constraintLayoutCheckBoxOptions.visibility = View.GONE
            binding.TFradioGroupOptions.visibility = View.GONE
            binding.shortAnswerView.visibility = View.VISIBLE

            adapter = ImgAddAdapter(mutableListOf(), requireActivity(), object :
                ImgAddAdapter.OnImagePickerListener {
                override fun openImagePicker() {
                    //添加图片的点击事件
                    checkStoragePermission()
                }
            })
            binding.imgRecyclerView.adapter = adapter
            binding.imgRecyclerView.layoutManager = LinearLayoutManager(binding.root.context,LinearLayoutManager.HORIZONTAL, false)

        } else if (showType == 5) {
            //判断题
            binding.radioGroupOptions.visibility = View.GONE
            binding.constraintLayoutCheckBoxOptions.visibility = View.GONE
            binding.TFradioGroupOptions.visibility = View.GONE
            binding.shortAnswerView.visibility = View.VISIBLE
            binding.imgRecyclerView.visibility = View.GONE

        }
    }

    fun getUserAnswer(): List<Int> {
        if (_binding == null) return emptyList()

        return when (question?.showType) {
            1 -> {
                // 单选题
                val selectedIndex = binding.radioGroupOptions.indexOfChild(
                    binding.radioGroupOptions.findViewById(binding.radioGroupOptions.checkedRadioButtonId)
                )
                listOf(selectedIndex)
            }

            2 -> {
                // 多选题
                binding.constraintLayoutCheckBoxOptions.children
                    .filterIsInstance<CheckBox>()
                    .mapIndexedNotNull { index, checkBox -> if (checkBox.isChecked) index else null }
                    .toList()
            }

            3 -> {
                val selectedIndex = binding.TFradioGroupOptions.indexOfChild(
                    binding.TFradioGroupOptions.findViewById(binding.TFradioGroupOptions.checkedRadioButtonId)
                )
                listOf(selectedIndex)
            }

            4 -> listOf()
            5 -> listOf()
            else -> emptyList()
        }


    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun checkStoragePermission() {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
            != PackageManager.PERMISSION_GRANTED
        ) {
            // 权限未被授予，申请权限
            requestPermissions(
                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE),
                PICK_IMAGE_REQUEST
            )
        }
        openImagePicker()
    }

    //打开图库
    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        startActivityForResult(intent, PICK_IMAGE_REQUEST)
    }
    fun getAdapter():ImgAddAdapter{
        return adapter
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                //添加图片
                adapter.updateImageUri(uri)
            }
        }
    }

}