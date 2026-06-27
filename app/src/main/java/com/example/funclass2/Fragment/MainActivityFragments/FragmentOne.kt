package com.example.funclass2.Fragment.MainActivityFragments

import com.example.funclass2.pojo.ClassInfo
import com.example.funclass2.pojo.GradeInfo
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.classroom.activity.ClassroomActivity
import com.example.funclass2.R
import com.example.funclass2.RecycleViewAdapter.GradeAdapter
import com.example.funclass2.RecycleViewAdapter.HomeworkAdapter
import com.example.funclass2.RecycleViewAdapter.MessageAdapter
import com.example.funclass2.RecycleViewAdapter.MyClassAdapter
import com.example.funclass2.data.local.PreferencesManager
import com.example.funclass2.databinding.FragmentOneBinding
import com.example.funclass2.pojo.Homework
import com.example.funclass2.pojo.Message
import com.example.funclass2.viewmodel.HomeViewModel
import com.example.funclass2.viewmodel.ViewModelFactory
import com.example.teacherclassroom.activity.TeacherClassroomActivity
import com.zhuangfei.timetable.TimetableView
import com.zhuangfei.timetable.listener.ISchedule
import com.zhuangfei.timetable.listener.OnDateBuildAapter
import com.zhuangfei.timetable.listener.OnSlideBuildAdapter
import com.zhuangfei.timetable.model.ScheduleSupport
import java.time.DayOfWeek
import java.time.LocalDate

class FragmentOne : Fragment(), MyClassAdapter.OnItemClickListener {

    private var _binding: FragmentOneBinding? = null
    private val binding get() = _binding!!
    private lateinit var messageAdapter: MessageAdapter
    private lateinit var homeworkAdapter: HomeworkAdapter
    private lateinit var myClassAdapter: MyClassAdapter
    private lateinit var gradeAdapter: GradeAdapter
    private lateinit var typeface: Typeface
    private lateinit var mTimetableView: TimetableView
    private val homeworkList = mutableListOf<Homework>()
    private val messages = mutableListOf<Message>()
    private val myClassList = ArrayList<ClassInfo>()
    private lateinit var viewModel: HomeViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentOneBinding.inflate(inflater, container, false)
        val view = binding.root

        val prefs = PreferencesManager(requireContext())
        viewModel = ViewModelProvider(requireActivity(), ViewModelFactory(prefs))[HomeViewModel::class.java]

        typeface = ResourcesCompat.getFont(requireContext(), R.font.mkt)!!

        initTimetableView()
        noticeTableSetup()
        homeworkTableSetup()
        myClassTableSetup()
        gradeTableSetup()
        binding.rvGrade.visibility = View.GONE

        observeViewModel()

        return view
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onStart() {
        super.onStart()
        viewModel.loadData()
    }

    private fun observeViewModel() {
        viewModel.uiState.observe(viewLifecycleOwner, Observer { state ->
            if (isAdded) {
                homeworkList.clear()
                homeworkList.addAll(state.homeworkList)
                homeworkAdapter.notifyDataSetChanged()

                messages.clear()
                messages.addAll(state.messages)
                messageAdapter.notifyDataSetChanged()

                if (state.scheduleList.isNotEmpty()) {
                    scheduleList.clear()
                    scheduleList.addAll(state.scheduleList)
                    mTimetableView.data(scheduleList).updateView()
                }

                myClassList.clear()
                val today = LocalDate.now()
                val dayOfWeekNumber = today.dayOfWeek.value
                state.scheduleList.forEach { schedule ->
                    if (schedule.day == dayOfWeekNumber) {
                        val classId = schedule.extras?.get("classId") as? Int ?: 0
                        myClassList.add(ClassInfo(schedule.name, "1", classId))
                    }
                }
                myClassAdapter.notifyDataSetChanged()

                binding.rvGrade.visibility = if (state.isLoggedIn) View.VISIBLE else View.GONE
            }
        })
    }

    private fun gradeTableSetup() {
        val gradeList = listOf(
            GradeInfo("七年级1班数学 课后作业1",95),
            GradeInfo("七年级1班语文 课后作业1",80),
            GradeInfo("七年级1班英语 课后作业1",75),
            GradeInfo("七年级1班物理 课后作业1",88),
            GradeInfo("七年级1班化学 课后作业1",89),
            GradeInfo("七年级1班数学 课后作业2",78),
            GradeInfo("七年级1班语文 课后作业2",65),
            GradeInfo("七年级1班英语 课后作业2",67),
            GradeInfo("七年级1班物理 课后作业2",86),
            GradeInfo("七年级1班化学 课后作业2",93),
            GradeInfo("七年级1班数学 课后作业3",93),
            GradeInfo("七年级1班语文 课后作业3",89),
            GradeInfo("七年级1班英语 课后作业3",94),
            GradeInfo("七年级1班物理 课后作业3",78),
            GradeInfo("七年级1班化学 课后作业3",79),
        )

        binding.rvGrade.layoutManager = LinearLayoutManager(requireContext())
        gradeAdapter = GradeAdapter(requireContext(), gradeList)
        binding.rvGrade.adapter = gradeAdapter
    }

    private fun myClassTableSetup() {
        binding.rvMyClass.layoutManager = LinearLayoutManager(requireContext())
        myClassAdapter = MyClassAdapter(requireContext(), myClassList, this)
        binding.rvMyClass.adapter = myClassAdapter
    }

    private fun homeworkTableSetup() {
        binding.rvHomework.layoutManager = LinearLayoutManager(requireContext())
        homeworkAdapter = HomeworkAdapter(requireContext(), homeworkList)
        binding.rvHomework.adapter = homeworkAdapter
    }

    private fun noticeTableSetup() {
        binding.rvNotice.layoutManager = LinearLayoutManager(requireContext())
        messageAdapter = MessageAdapter(requireContext(), messages)
        binding.rvNotice.adapter = messageAdapter
    }

    private val scheduleList = ArrayList<com.zhuangfei.timetable.model.Schedule>()

    private fun initTimetableView() {
        mTimetableView = binding.timetableView

        mTimetableView.data(scheduleList)
            .curWeek(1)
            .itemHeight(120)
            .showView()

        mTimetableView.callback(null as ISchedule.OnDateBuildListener?)
            .updateDateView()

        mTimetableView.callback(object : OnDateBuildAapter() {
            override fun onBuildDayLayout(mInflate: LayoutInflater, pos: Int, width: Int, height: Int): View? {
                if (!isAdded) return null
                val v: View = mInflate.inflate(com.zhuangfei.android_timetableview.sample.R.layout.item_dateview, null, false)
                val dayTextView = v.findViewById<TextView>(R.id.id_week_day)
                dayTextView.text = dateArray[pos]
                dayTextView.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.black))
                dayTextView.typeface = typeface

                textViews[pos] = v.findViewById(com.zhuangfei.android_timetableview.sample.R.id.id_week_date)
                layouts[pos] = v.findViewById(R.id.id_week_layout)

                val parentLayout = binding.root.findViewById<ViewGroup>(R.id.timeTableLayout)
                parentLayout.viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
                    override fun onGlobalLayout() {
                        parentLayout.viewTreeObserver.removeOnGlobalLayoutListener(this)
                        val parentWidth = parentLayout.width
                        val lp = LinearLayout.LayoutParams((parentWidth - mTimetableView.monthWidth()) / 7, height)
                        layouts[pos].layoutParams = lp
                    }
                })

                textViews[pos].text = weekDates[pos] + "日"
                textViews[pos].setTextColor(ContextCompat.getColor(requireContext(), android.R.color.black))
                textViews[pos].typeface = typeface
                return v
            }

            override fun onUpdateDate(curWeek: Int, targetWeek: Int) {
                if (!isAdded) return
                if (textViews == null || textViews.size < 8) return
                weekDates = ScheduleSupport.getDateStringFromWeek(curWeek, targetWeek)
                val month = weekDates[0].toInt()
                textViews[0].text = "$month 月"
                textViews[0].setTextColor(ContextCompat.getColor(requireContext(), android.R.color.black))
                textViews[0].typeface = typeface
                for (i in 1..7) {
                    if (textViews[i] != null) {
                        textViews[i].text = weekDates[i] + "日"
                        textViews[i].setTextColor(ContextCompat.getColor(requireContext(), android.R.color.black))
                        textViews[i].typeface = typeface
                    }
                }
            }
        }).updateDateView()

        val times = arrayOf(
            "08:00\n08:40", "08:45\n09:25", "09:45\n10:25", "10:30\n11:10",
            "11:15\n11:55", "13:30\n14:10", "14:15\n14:55", "15:15\n15:55",
            "16:00\n16:40", "16:45\n17:25", "18:30\n19:10", "19:15\n19:55"
        )
        val slideAdapter = OnSlideBuildAdapter()
        slideAdapter.setTimes(times)
        mTimetableView.callback(slideAdapter)
        mTimetableView.updateSlideView()
    }

    override fun onItemClick(classInfo: ClassInfo) {
        val sharedPreferences = activity?.getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
        val userRole = sharedPreferences?.getString("userRole", null)
        val userId = sharedPreferences?.getInt("userId", 0)
        Log.d("sadxs", "onItemClick: $userRole")

        if (classInfo.status == "1" && userRole == "1") {
            val intent = Intent(binding.root.context, ClassroomActivity::class.java).apply {
                putExtra("classId", classInfo.classId)
                putExtra("className", classInfo.className)
                putExtra("userId", userId)
            }
            binding.root.context.startActivity(intent)
        } else if (classInfo.status == "1" && userRole == "2") {
            val intent = Intent(binding.root.context, TeacherClassroomActivity::class.java).apply {
                putExtra("classId", classInfo.classId)
                putExtra("className", classInfo.className)
            }
            binding.root.context.startActivity(intent)
        }
    }
}
