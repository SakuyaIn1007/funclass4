package com.example.group

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.request.RequestOptions
import com.example.group.adapter.LeftRecyclerViewAdapter
import com.example.group.adapter.RightRecyclerViewAdapter
import com.example.group.databinding.GroupLayoutBinding
import com.example.group.response.ClassInfo
import com.example.group.response.StudentGroupInfo
import com.example.group.viewmodel.GroupViewModel

class GroupActivity : BaseActivity() {
    private lateinit var binding: GroupLayoutBinding
    private lateinit var classInfoList: List<ClassInfo>
    private lateinit var studentGroupInfoList: ArrayList<StudentGroupInfo>
    private lateinit var classInfo: ClassInfo
    private val TAG = "---"
    private var userRole: String? = null

    private val gson = com.google.gson.Gson()
    private var leftRecyclerViewAdapter: LeftRecyclerViewAdapter? = null
    private var rightRecyclerViewAdapter: RightRecyclerViewAdapter? = null

    private lateinit var viewModel: GroupViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = GroupLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val sharedPreferences = getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
        userRole = sharedPreferences.getString("userRole", null)

        val prefs = org.jxxy.debug.common.data.PreferencesManager(this)
        viewModel = ViewModelProvider(this, org.jxxy.debug.common.data.BaseViewModelFactory(prefs))
            .get(GroupViewModel::class.java)

        observeViewModel()

        binding.backup.setOnClickListener {
            finish()
        }
        if ("1".equals(userRole)) {
            spinnerClick()
            joinClickStu()
        } else {
            binding.root.setBackgroundColor(Color.parseColor("#f7ebda"))
            manageClick()
            teacherInit()
        }
    }

    private fun observeViewModel() {
        viewModel.classInfoList.observe(this) { classList ->
            classInfoList = classList
            if (leftRecyclerViewAdapter == null) {
                leftRecyclerViewAdapter = LeftRecyclerViewAdapter(classInfoList,
                    object : LeftRecyclerViewAdapter.LeftClickInterface {
                        override fun leftClickMethod(info: ClassInfo) {
                            classInfo = info
                            classInfo.classId?.let {
                                rightRecyclerViewAdapter?.setClassId(it)
                            }
                            Log.e(TAG, "classId:" + classInfo.classId)
                            classInfo.classId?.let { viewModel.getClassInfo(it) }
                        }
                    })
                binding.leftRecyclerView.adapter = leftRecyclerViewAdapter
                binding.leftRecyclerView.layoutManager =
                    LinearLayoutManager(binding.root.context)
            } else {
                leftRecyclerViewAdapter!!.setList(classInfoList)
            }
            leftRecyclerViewAdapter!!.notifyDataSetChanged()
        }

        viewModel.groupInfoData.observe(this) { groupInfoData ->
            val groupInfo = groupInfoData.groupInfo
            val classInfoData = groupInfo.classes
            studentGroupInfoList = groupInfo.studentGroupInfos

            binding.courseName.text = classInfoData.className
            Glide.with(binding.root)
                .load(groupInfo.teacherImg)
                .apply(RequestOptions.bitmapTransform(CircleCrop()))
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(binding.teacherImg)
            binding.rightRecyclerView.smoothScrollToPosition(0)
            binding.teacherName.text = "任课教师:" + groupInfo.teacherName
            binding.title.text = "教室:" + (classInfoData.classPlace ?: "")
            binding.classWeek.text = classInfoData.classWeek

            if (rightRecyclerViewAdapter == null) {
                rightRecyclerViewAdapter =
                    RightRecyclerViewAdapter(
                        binding,
                        classInfoData.classId,
                        studentGroupInfoList,
                        userRole,
                        org.jxxy.debug.common.data.PreferencesManager(this).userId,
                        classInfoData.teacherId
                    )
                binding.rightRecyclerView.layoutManager =
                    GridLayoutManager(binding.root.context, 2)
                binding.rightRecyclerView.adapter = rightRecyclerViewAdapter
            } else {
                rightRecyclerViewAdapter!!.setList(studentGroupInfoList)
            }
        }

        viewModel.joinButtonState.observe(this) { state ->
            binding.join.text = state.text
            if (state.isJoined) {
                binding.joinCard.setCardBackgroundColor(Color.parseColor("#f54a45"))
            } else {
                binding.joinCard.setCardBackgroundColor(Color.parseColor("#32CD32"))
            }
        }

        viewModel.errorMessage.observe(this) { msg ->
            Toast.makeText(binding.root.context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    private fun spinnerClick() {
        binding.spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                adapterView: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                var selectedItem: String? = adapterView?.getItemAtPosition(position).toString()
                Toast.makeText(binding.root.context, selectedItem, Toast.LENGTH_SHORT).show()
                selectedItem = when (selectedItem) {
                    "全部" -> null
                    else -> selectedItem
                }
                viewModel.loadClasses(selectedItem)
            }

            override fun onNothingSelected(adapterView: AdapterView<*>?) {
                Toast.makeText(binding.root.context, "没有选中", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun joinClickStu() {
        binding.join.setOnClickListener {
            val text = binding.join.text
            if ("取消加入" == text) {
                viewModel.joinCourse("deleteCourse")
            } else {
                viewModel.joinCourse("joinCourse")
            }
        }
    }

    private fun manageClick() {
        binding.join.setOnClickListener {
            val text = binding.join.text
            if ("锁定分组" == text) {
                Toast.makeText(binding.root.context, "锁定之后，学生无法更改分组", Toast.LENGTH_SHORT).show()
                binding.join.text = "取消锁定"
                binding.joinCard.setCardBackgroundColor(Color.parseColor("#f15640"))
            } else {
                binding.join.text = "锁定分组"
                binding.joinCard.setCardBackgroundColor(Color.parseColor("#15bc84"))
            }
        }
    }

    private fun teacherInit() {
        binding.spinner.visibility = View.GONE
        viewModel.queryTeacherClasses()
    }
}
