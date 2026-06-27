package com.example.group.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.request.RequestOptions
import com.example.group.databinding.CustomCheckboxBinding
import com.example.group.response.StudentGroupInfo

class DialogRecyclerViewAdapter(
    // 所有学生
    private var allList: List<StudentGroupInfo>,
    // 当前组的学生
    private var selectedList: List<StudentGroupInfo>,
    private var groupId:Int
) : RecyclerView.Adapter<DialogRecyclerViewAdapter.ViewHolder>() {
    private var changeList:MutableList<StudentGroupInfo> = mutableListOf()

    // DiffUtil.Callback 实现
    private val diffCallback = object : DiffUtil.Callback() {
        override fun getOldListSize(): Int = allList.size
        override fun getNewListSize(): Int = allList.size

        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return allList[oldItemPosition].studentId == allList[newItemPosition].studentId
        }

        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return allList[oldItemPosition] == allList[newItemPosition]
        }
    }

    // 更新数据并通知
    fun updateData(newList: List<StudentGroupInfo>) {
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        allList = newList
        diffResult.dispatchUpdatesTo(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = CustomCheckboxBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = allList.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val studentGroupInfo = allList[position]
        holder.bind(studentGroupInfo)
    }

    inner class ViewHolder(private val binding: CustomCheckboxBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(studentGroupInfo: StudentGroupInfo) {
            Glide.with(binding.root)
                .load(studentGroupInfo.studentImg)
                .apply(RequestOptions.bitmapTransform(CircleCrop()))
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(binding.imageViewAvatar)
            binding.textViewName.text = studentGroupInfo.studentName

            // 根据 selectedList 设置 CheckBox 的选中状态
            binding.checkBox.isChecked = selectedList.any { it.studentId == studentGroupInfo.studentId }

            // 设置 CheckBox 状态监听器
            binding.checkBox.setOnCheckedChangeListener { _, isChecked ->
                // 查找在 changeList 中是否存在与 studentGroupInfo 相同的学生
                val existingStudent = changeList.find { it.studentId == studentGroupInfo.studentId }

                if (isChecked) {
                    if (existingStudent != null) {
                        // 更新现有学生的 groupId
                        existingStudent.groupId = groupId
                        val index = changeList.indexOf(existingStudent)
                        if (index != -1) {
                            changeList[index] = existingStudent
                        }
                    } else {
                        // 添加新学生到 changeList
                        studentGroupInfo.groupId = groupId
                        changeList.add(studentGroupInfo)
                    }
                } else {
                    if (existingStudent != null) {
                        // 更新现有学生的 groupId 为默认值
                        existingStudent.groupId = 1
                        val index = changeList.indexOf(existingStudent)
                        if (index != -1) {
                            changeList[index] = existingStudent
                        }
                    } else {
                        // 添加学生到 changeList 并设置默认值
                        studentGroupInfo.groupId = 1
                        changeList.add(studentGroupInfo)
                    }
                }

                Log.e("???", "bind: $changeList" )
            }

        }
    }
    fun getChangeList():MutableList<StudentGroupInfo>{
        return changeList
    }
}
