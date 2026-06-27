package com.example.testwork.fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.testwork.AnswerActivity
import com.example.testwork.ExamActivity
import com.example.testwork.ResultActivity
import com.example.testwork.TestworkActivity
import com.example.testwork.adapters.ExamAdapter
import com.example.testwork.databinding.FragmentExamBinding
import com.example.testwork.pojo.Exam
import com.example.testwork.viewmodel.ExamListViewModel
import org.jxxy.debug.common.data.PreferencesManager

class ExamFragment : Fragment() {

    private var _binding: FragmentExamBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: ExamAdapter
    private val exams = mutableListOf<Exam>()

    private var correctAnswersCount: Int = 0
    private var totalQuestionsCount: Int = 0
    private var timeTaken: Long = 0L
    private var fromResultActivity: Boolean = false
    private var testIdList: List<Int> = emptyList()
    private var isCorrectList: MutableList<Boolean>? = null

    private lateinit var viewModel: ExamListViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentExamBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.let {
            correctAnswersCount = it.getInt("correctAnswersCount", 0)
            totalQuestionsCount = it.getInt("totalQuestionsCount", 0)
            timeTaken = it.getLong("timeTaken", 0L)
            fromResultActivity = true
            testIdList = it.getIntegerArrayList("testIdList")?.toList() ?: emptyList()
            isCorrectList = it.getBooleanArray("isCorrectArray")?.toList()?.toMutableList()
        }

        val prefs = PreferencesManager(requireContext())
        viewModel = ViewModelProvider(this, org.jxxy.debug.common.data.BaseViewModelFactory(prefs))
            .get(ExamListViewModel::class.java)

        adapter = ExamAdapter(exams, object : ExamAdapter.OnItemClickListener {
            override fun onItemClick(exam: Exam) {
                if (fromResultActivity && exam.examId in testIdList) {
                    val resultIntent = Intent(requireContext(), ResultActivity::class.java)
                    resultIntent.putExtra("correctAnswersCount", correctAnswersCount)
                    resultIntent.putExtra("totalQuestionsCount", totalQuestionsCount)
                    resultIntent.putExtra("timeTaken", timeTaken)

                    val isCorrectArray = isCorrectList?.toBooleanArray()
                    resultIntent.putExtra("isCorrectArray", isCorrectArray)

                    startActivity(resultIntent)
                } else {
                    val intent = Intent(requireContext(), ExamActivity::class.java)
                    intent.putExtra("examId", exam.examId)
                    startActivityForResult(intent, 2)
                }
            }
        })

        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())

        viewModel.exams.observe(viewLifecycleOwner) { examList ->
            exams.clear()
            exams.addAll(examList)
            adapter.notifyDataSetChanged()
        }

        viewModel.loadExams()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 2 && resultCode == 1) {
            if (data != null) {
                (activity as? TestworkActivity)?.acceptIntent(data)

                val resultIntent = Intent(requireContext(), ResultActivity::class.java)
                resultIntent.putExtra("navigateToHomework", data.getBooleanExtra("navigateToHomework", false))
                resultIntent.putExtra("testId", data.getIntExtra("testId", 0))
                resultIntent.putExtra("correctAnswersCount", data.getIntExtra("correctAnswersCount", 0))
                resultIntent.putExtra("totalQuestionsCount", data.getIntExtra("totalQuestionsCount", 0))
                resultIntent.putExtra("timeTaken", data.getLongExtra("timeTaken", 0))
                resultIntent.putExtra("isCorrectArray", data.getBooleanArrayExtra("isCorrectArray"))
                startActivity(resultIntent)
            }
        }
    }

}
