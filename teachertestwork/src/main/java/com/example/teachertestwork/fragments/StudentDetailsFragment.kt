package com.example.teachertestwork.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.teachertestwork.R
import com.example.teachertestwork.adapters.QuestionAdapter
import com.example.teachertestwork.databinding.FragmentStudentDetailsBinding
import com.example.teachertestwork.pojo.Question

class StudentDetailsFragment : Fragment() {

    private var _binding: FragmentStudentDetailsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentStudentDetailsBinding.inflate(inflater, container, false)

        val studentId = arguments?.getInt("studentId")
        binding.tvStudentId.text="学号:"+studentId

        val studentName=arguments?.getString("studentName")
        binding.tvStudentName.text="姓名:"+studentName

        val questionList = generateRandomQuestions()

        binding.rvQuestions.layoutManager = LinearLayoutManager(requireContext())
        binding.rvQuestions.adapter = QuestionAdapter(questionList)

        return binding.root
    }

    private fun generateRandomQuestions(): List<Question> {
        val questions = mutableListOf<Question>()
        val sampleQuestions = listOf(
            "1.小李和小陆从A地出发，骑自行车沿同一条路行驶到B地，他们离出发地的距离 s(单位:km)和行驶时间:(单位:h)之间的函数关系的图象如图所示，根据图中信息，有下列说法:\n" +
                    "(1)他们都行驶了 20 km;\n" +
                    "(2)小陆全程共用了 1.5h;*\n" +
                    "(3)小李和小陆相遇后，小李的速度小于小陆的速度;\n" +
                    "(4)小李在途中停留了 0.5h.\n" +
                    "其中正确的有",
            "2.某小组5名同学在一周内参加家务劳动的时间如下表所示，关于“劳动时间的这组数据，下列说法正确的是",
            "3.下表记录了甲、乙、丙、丁四名跳远运动员选拔赛成绩的平均数x与方差。根据表中数据，要从中选择一名成绩好又发挥稳定的运动员参加比赛，应该选择：",
            "4.已知a+b=4，ab=-12，求a^2+b^2的值?",
            "5.在直角坐标系中，点A(2，3)关于x轴的对称点坐标为____。"
        )

        val sampleOptions = listOf(
            listOf("A.4个","B.3个","C.2个","D.1个"),
            listOf("A.中位数是 4，平均数是 3.75","B.众数是 4，平均数是 3.75","C.中位数是 4，平均数是 3.8","D.众数是 2，平均数是 3.8"),
            listOf("A.甲","B.乙","C.丙","D.丁"),
            listOf("", "", "", ""),
            listOf("", "", "", "")
        )

        val studentAnswers = listOf("A.4个", "B.众数是 4，平均数是 3.75", "C.丙 D.丁", "", "(2,-3)")

        val sampleImages = listOf(
            R.drawable.question_img3,
            R.drawable.question_img4,
            R.drawable.question_img5,
            null,
            null,
        )

        for (i in sampleQuestions.indices) {
            questions.add(
                Question(
                    questionContent = sampleQuestions[i],
                    options = sampleOptions[i],
                    studentAnswer = studentAnswers[i],
                    questionImageRes = sampleImages[i]
                )
            )
        }

        return questions
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
