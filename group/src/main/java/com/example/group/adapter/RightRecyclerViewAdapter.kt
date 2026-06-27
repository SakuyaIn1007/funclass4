package com.example.group.adapter

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.cardview.widget.CardView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.group.R
import com.example.group.databinding.DialogManageBinding
import com.example.group.databinding.GroupLayoutBinding
import com.example.group.databinding.ItemRightBinding
import com.example.group.response.GroupInfoResponse
import com.example.group.response.StudentGroupInfo
import com.google.gson.Gson
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException

class RightRecyclerViewAdapter(
    private val activityBinding: GroupLayoutBinding,
    private var classId: Int?,
    private var list: MutableList<StudentGroupInfo>,
    private var userRole: String?,
    private var userId: Int,
    private var teacherId: Int?
) : RecyclerView.Adapter<RightRecyclerViewAdapter.RightRecyclerViewHolder>() {
    private lateinit var binding: ItemRightBinding
    private val gson = Gson()
    private val baseurl = "47.121.185.247"
    private val TAG = "---"

    //存储上一状态的组件
    private var lastImageView: ImageView? = null
    private var lastView: ConstraintLayout? = null
    private var lastView2: ConstraintLayout? = null

    // 在 Activity 或 Fragment 中
    //一个班几个组
    private val groupNum = 6
    private val handler = Handler(Looper.getMainLooper())
    // 在构造函数中调用 removeTeacher 方法
    init {
        removeTeacher()
    }
    private fun removeTeacher(){
        // 获取所有符合条件的学生
        val info = list.filter { it.studentId == teacherId }
        // 从列表中移除符合条件的学生
        info.forEach { student ->
            list.remove(student)
        }
    }
    inner class RightRecyclerViewHolder(
        private val binding: ItemRightBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(
            groupId: Int,
            groupName: String,
            manager: LinearLayoutManager,
            adapter: ItemRecyclerViewAdapter,
            dialogAdapter: DialogRecyclerViewAdapter,
            isHave: Boolean
        ) {
            binding.groupName.text = groupName
            binding.recyclerView.layoutManager = manager
            binding.recyclerView.adapter = adapter
            val dialog: AlertDialog?
            if ("1".equals(userRole)) {
                dialog = null
            } else {
                dialog = dialogInit(dialogAdapter)
                binding.img.setImageResource(R.drawable.manage)
                binding.bottombar.setBackgroundColor(Color.parseColor("#AA75d6bb"))
            }
            if (isHave) {
                // 恢复之前的状态
                lastImageView?.setImageResource(R.drawable.genjin)
                lastView2?.setBackgroundColor(Color.parseColor("#33898989"))
                lastView?.background = null
                // 更新当前状态
                binding.bottombar.setBackgroundColor(Color.parseColor("#75d6bb"))
                binding.img.setImageResource(R.drawable.added)
                binding.view.background =
                    ContextCompat.getDrawable(binding.root.context, R.drawable.back_group1)
                // 更新记录
                lastImageView = binding.img
                lastView = binding.view
                lastView2 = binding.bottombar
            }
            //img点击事件
            binding.img.setOnClickListener {
                joinGroup(groupId, dialog)
            }
        }
        fun dialogInit(
            dialogAdapter: DialogRecyclerViewAdapter,
        ): AlertDialog {
            // 弹窗
            val dialogBuilder = AlertDialog.Builder(binding.root.context)
            val dialogBinding = DialogManageBinding.inflate(
                LayoutInflater.from(binding.root.context),
                binding.root,
                false
            )
            // 确保每次都创建新的适配器实例并传递数据
            dialogAdapter.notifyDataSetChanged()
            dialogBinding.dialogRecyclerView.adapter = dialogAdapter
            dialogBinding.dialogRecyclerView.layoutManager =
                LinearLayoutManager(binding.root.context)
            dialogBuilder.setView(dialogBinding.root)
            dialogBuilder.setPositiveButton("确定") { dialog, which ->
                // 在这里处理点击“确定”按钮后的逻辑
                //得到发生改变的学生列表
                val changeList = dialogAdapter.getChangeList()
                //上传服务器更新
                for (studentGroupInfo in changeList) {
                    teacherManageClass(studentGroupInfo)
                }
            }
            // 设置取消按钮
            dialogBuilder.setNegativeButton("取消") { dialog, _ ->
                dialog.dismiss() // 取消对话框
            }
            val dialog = dialogBuilder.create()
            return dialog
        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RightRecyclerViewHolder {
        binding = ItemRightBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RightRecyclerViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return groupNum
    }

    override fun onBindViewHolder(holder: RightRecyclerViewHolder, position: Int) {
        // 由于我们将在ItemRecyclerViewAdapter内部处理过滤，这里直接传递原始的list
        val groupStudentList =
            list.filter { it.groupId == position + 1}
        var isHave = false
        for (studentGroupInfo in groupStudentList) {
            if (studentGroupInfo.studentId == userId && !"2".equals(userRole)) {
                isHave = true
            }
        }
        // 如果ItemRecyclerViewAdapter需要groupId作为参数，你可以传递position + 1
        val groupName = "第 ${position + 1} 小组"
        // 假设ItemRecyclerViewAdapter构造函数接受一个List和groupId
        holder.bind(
            (position + 1),
            groupName,
            GridLayoutManager(holder.itemView.context, 5),
            ItemRecyclerViewAdapter(groupStudentList),
            DialogRecyclerViewAdapter(
                list as ArrayList<StudentGroupInfo>,
                groupStudentList,
                position + 1
            ),
            isHave
        )
    }

    fun setList(list: MutableList<StudentGroupInfo>) {
        this.list = list
        removeTeacher()
        //刷新每个组
        notifyDataSetChanged()
    }

    fun joinGroup(groupId: Int, dialog: AlertDialog?) {
        if ("1".equals(userRole)) {
            // 发起网络请求
            val client = OkHttpClient()
            val url = HttpUrl.Builder()
                .scheme("http")
                .host(baseurl)
                .port(8888)
                .addEncodedPathSegment("userclass")
                .addEncodedPathSegment("joinGroup")
                .build()

            val jsonBody = """{"classId": $classId, "groupId": $groupId }"""
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = jsonBody.toRequestBody(mediaType)
            Log.e(TAG, jsonBody)

            val sharedPreferences =
                binding.root.context.getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
            val token = sharedPreferences.getString("token", null)
            Log.e(TAG, "token: $token")

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .header("satoken", "$token")
                .build()

            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    Log.e(TAG, "Network request failed", e)
                    // 这里可以添加用户通知或重试逻辑
                }

                override fun onResponse(call: Call, response: Response) {
                    Log.e(TAG, response.body?.string().toString())
                    if (response.code == 200) {
                        updateView()
                    }
                }
            })
        } else {
            dialog?.show()
            // 设置对话框宽度和高度
            dialog?.window?.let { window ->
                val layoutParams = window.attributes
                layoutParams.width =
                    (binding.root.resources.displayMetrics.widthPixels * 0.3).toInt()
                layoutParams.height =
                    (binding.root.resources.displayMetrics.heightPixels * 0.7).toInt()
                window.attributes = layoutParams
            }
        }

    }

    private fun updateView() {
        //重新拉取分组信息
        val client = OkHttpClient()
        val url = HttpUrl.Builder()
            .scheme("http")
            .host(baseurl)
            .port(8888)
            .addEncodedPathSegment("userclass")
            .addEncodedPathSegment("getCourseCondition")
            .addQueryParameter("classId", classId.toString())
            .build()

        val request = Request.Builder()
            .url(url)
            .get()
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                TODO("Not yet implemented")
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    val resBody = response.body?.string()
                    val response =
                        gson.fromJson(resBody, GroupInfoResponse::class.java)
                    val groupInfoData = response.data

                    val groupInfo = groupInfoData.groupInfo
                    val studentGroupInfoList = groupInfo.studentGroupInfos

                    //更新视图
                    handler.post {
                        setList(studentGroupInfoList)
                        if ("1".equals(userRole)) {
                            activityBinding.join.text = "取消加入"
                            activityBinding.joinCard.setCardBackgroundColor(
                                Color.parseColor(
                                    "#f54a45"
                                )
                            )
                        }
                    }

                }
            }
        })
    }

    private fun teacherManageClass(studentGroupInfo: StudentGroupInfo) {
        val client = OkHttpClient()
        val url = HttpUrl.Builder()
            .scheme("http")
            .host(baseurl)
            .port(8888)
            .addEncodedPathSegment("userclass")
            .addEncodedPathSegment("joinGroup")
            .build()

        val jsonBody =
            """{"classId": $classId, "groupId": ${studentGroupInfo.groupId},"userId": "${studentGroupInfo.studentId}"}"""
        val mediaType = "application/json; charset=utf-8".toMediaType()
        val requestBody = jsonBody.toRequestBody(mediaType)
        Log.e(TAG, jsonBody)

        val sharedPreferences =
            binding.root.context.getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
        val token = sharedPreferences.getString("token", null)
        Log.e(TAG, "token: $token")

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .header("satoken", "$token")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                TODO("Not yet implemented")
            }

            override fun onResponse(call: Call, response: Response) {
                Log.e(TAG, response.body?.string().toString())
                updateView()
            }
        })
    }

    fun setClassId(classId: Int) {
        this.classId = classId
    }
}