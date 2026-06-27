package com.example.funclass2.Fragment.MainActivityFragments

import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.LifecycleOwner
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.funclass2.R
import com.example.funclass2.RecycleViewAdapter.AnalyseAdapter
import com.example.funclass2.RecycleViewAdapter.MessageToTeacherAdapter
import com.example.funclass2.RecycleViewAdapter.MyClassAdapter
import com.example.funclass2.RecycleViewAdapter.RatingAdapter
import com.example.funclass2.data.local.PreferencesManager
import com.example.funclass2.databinding.FragmentTeacherBinding
import com.example.funclass2.pojo.AnalyseData
import com.example.funclass2.pojo.ClassInfo
import com.example.funclass2.pojo.LeaveMessageData
import com.example.funclass2.pojo.RankingInfo
import com.example.funclass2.utils.AndroidChartInit
import com.example.funclass2.viewmodel.TeacherUiState
import com.example.funclass2.viewmodel.TeacherViewModel
import com.example.funclass2.viewmodel.ViewModelFactory
import com.example.teacherclassroom.activity.TeacherClassroomActivity
import com.example.teachertestwork.TeacherTestworkActivity
import com.example.thelesson.TeaLessonActivity
import com.zhuangfei.timetable.TimetableView
import com.zhuangfei.timetable.listener.ISchedule
import com.zhuangfei.timetable.listener.OnDateBuildAapter
import com.zhuangfei.timetable.listener.OnSlideBuildAdapter
import com.zhuangfei.timetable.model.Schedule
import com.zhuangfei.timetable.model.ScheduleSupport
import org.jxxy.debug.Activitys.LoadInformActivity

class FragmentTeacher : Fragment(), MyClassAdapter.OnItemClickListener {
    private lateinit var binding: FragmentTeacherBinding
    private val list = ArrayList<LeaveMessageData>()
    private val analyseList = ArrayList<AnalyseData>()
    private lateinit var ratingAdapter: RatingAdapter
    private lateinit var typeface: Typeface
    private val scheduleList = ArrayList<Schedule>()
    private val myClassList = ArrayList<ClassInfo>()
    private lateinit var myClassAdapter: MyClassAdapter
    private lateinit var messageAdapter: MessageToTeacherAdapter
    private lateinit var analyseAdapter: AnalyseAdapter

    private val viewModel: TeacherViewModel by viewModels {
        ViewModelFactory(PreferencesManager(requireContext()))
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentTeacherBinding.inflate(inflater, container, false)
        typeface = ResourcesCompat.getFont(requireContext(), R.font.mkt)!!
        myClassAdapter = MyClassAdapter(requireContext(), myClassList, this)

        initTimetableView()
        init()
        adapterInit()

        spinnersInit()

        AndroidChartInit(binding.barChart)

        observerViewModel()

        return binding.root
    }

    private fun spinnersInit() {
        val options = arrayOf("七年级一班语文", "七年级二班语文", "七年级三班语文", "七年级四班语文")
        val adapter = ArrayAdapter(requireContext(), R.layout.spinner_item, options)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinner1.adapter = adapter

        val options2 = arrayOf("七年级一班月考1", "七年级一班月考2", "七年级二班月考1", "七年级二班月考2")
        val adapter2 = ArrayAdapter(requireContext(), R.layout.spinner_item, options2)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinner2.adapter = adapter2
    }

    private fun adapterInit() {
        messageAdapter = MessageToTeacherAdapter(list)
        binding.messageRecyclerView.adapter = messageAdapter
        binding.messageRecyclerView.layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)

        analyseAdapter = AnalyseAdapter(analyseList)
        binding.analyseAdapter.adapter = analyseAdapter
        binding.analyseAdapter.layoutManager = LinearLayoutManager(binding.root.context)
    }

    private fun init() {
        val sharedPreferences =
            binding.root.context.getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
        val userId = sharedPreferences.getInt("userId", 0)

        binding.workCard.setOnClickListener {
            val intent = Intent(
                binding.root.context,
                TeacherTestworkActivity::class.java
            ).apply {
                putExtra("userId", userId)
            }
            binding.root.context.startActivity(intent)
        }
        binding.noticeCard.setOnClickListener {
            val intent = Intent(binding.root.context, LoadInformActivity::class.java)
            binding.root.context.startActivity(intent)
        }
        binding.liveCard.setOnClickListener {
            val intent = Intent(binding.root.context, TeaLessonActivity::class.java).apply {
                putExtra("userId", userId)
            }
            binding.root.context.startActivity(intent)
        }
    }

    private fun initTimetableView() {
        binding.timetableView.data(scheduleList)
            .curWeek(1)
            .itemHeight(120)
            .showView()
        binding.timetableView.callback(null as ISchedule.OnDateBuildListener?)
            .updateDateView()
        binding.timetableView.callback(object : OnDateBuildAapter() {
            override fun onBuildDayLayout(mInflate: LayoutInflater, pos: Int, width: Int, height: Int): View? {
                val v: View = mInflate.inflate(com.zhuangfei.android_timetableview.sample.R.layout.item_dateview, null, false)
                val dayTextView = v.findViewById<TextView>(R.id.id_week_day)
                dayTextView.text = dateArray[pos]
                dayTextView.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.black))
                dayTextView.typeface = typeface
                textViews[pos] = v.findViewById<TextView>(com.zhuangfei.android_timetableview.sample.R.id.id_week_date)
                layouts[pos] = v.findViewById(R.id.id_week_layout)
                val parentLayout = binding.root.findViewById<ViewGroup>(R.id.timeTableLayout)
                parentLayout.viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
                    override fun onGlobalLayout() {
                        parentLayout.viewTreeObserver.removeOnGlobalLayoutListener(this)
                        val parentWidth = parentLayout.width
                        val lp = LinearLayout.LayoutParams((parentWidth - binding.timetableView.monthWidth()) / 7, height)
                        layouts[pos].layoutParams = lp
                    }
                })
                textViews[pos].text = weekDates[pos] + "日"
                textViews[pos].setTextColor(ContextCompat.getColor(requireContext(), android.R.color.black))
                textViews[pos].typeface = typeface
                return v
            }

            override fun onUpdateDate(curWeek: Int, targetWeek: Int) {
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
        binding.timetableView.callback(slideAdapter)
        binding.timetableView.updateSlideView()
    }

    private fun observerViewModel() {
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            updateSchedule(state)
            updateMyClass(state)
            updateMessages(state)
            updateAnalyse(state)
            updateRating(state)
        }
    }

    private fun updateSchedule(state: TeacherUiState) {
        scheduleList.clear()
        scheduleList.addAll(state.scheduleList)
        binding.timetableView.data(scheduleList).updateView()
    }

    private fun updateMyClass(state: TeacherUiState) {
        myClassList.clear()
        myClassList.addAll(state.myClassList)
        myClassAdapter.notifyDataSetChanged()
    }

    private fun updateMessages(state: TeacherUiState) {
        list.clear()
        list.addAll(state.leaveMessages)
        messageAdapter.notifyDataSetChanged()
    }

    private fun updateAnalyse(state: TeacherUiState) {
        analyseList.clear()
        analyseList.addAll(state.analyseDataList)
        analyseAdapter.notifyDataSetChanged()
    }

    private fun updateRating(state: TeacherUiState) {
        binding.rvRating.layoutManager = LinearLayoutManager(context)
        ratingAdapter = RatingAdapter(state.rankingList.toMutableList())
        binding.rvRating.adapter = ratingAdapter
    }

    override fun onItemClick(classInfo: ClassInfo) {
    }

    companion object {
        var textViews = arrayOfNulls<TextView>(8)
        var layouts = arrayOfNulls<View>(8)
        var dateArray = arrayOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
        var weekDates = arrayOfNulls<String>(8)
    }
}
