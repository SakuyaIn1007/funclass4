package com.example.thelesson.fragment

import android.graphics.Rect
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.thelesson.R
import com.example.thelesson.adapter.Member
import com.example.thelesson.adapter.MemberAdapter


class MembersFragment : Fragment() {
    private lateinit var memberAdapter: MemberAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var memberList: MutableList<Member>

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_members, container, false)

        // 初始化 RecyclerView
        recyclerView = view.findViewById(R.id.recyclerView)
        recyclerView.layoutManager = GridLayoutManager(requireContext(),3)
        // 初始化数据
        memberList = mutableListOf(
            Member(R.drawable.stu1, "刘三","已签到"),
            Member(R.drawable.stu2, "李四","已签到"),
            Member(R.drawable.stu3, "王五","已签到"),
            Member(R.drawable.stu4,"赵六","已签到"),
            Member(R.drawable.stu5,"钱七","已签到"),
            Member(R.drawable.stu6, "李明华","已签到"),
            Member(R.drawable.stu7, "刘婉儿","未签到"),
            Member(R.drawable.stu8, "王伟杰","已签到"),
            Member(R.drawable.stu9,"刘静芳","已签到"),
            Member(R.drawable.stu1,"陈志强","已签到"),
            Member(R.drawable.stu2, "杨丽娜","已签到"),
            Member(R.drawable.stu3, "赵磊","已签到"),
            Member(R.drawable.stu4, "吴婷婷","已签到"),
            Member(R.drawable.stu5,"黄晓峰","已签到"),
            Member(R.drawable.stu6,"周小雪","已签到")
        )

        // 设置适配器
        memberAdapter = MemberAdapter(memberList){ _ ->
            // 切换签到状态
        }
        recyclerView.adapter = memberAdapter
        // 排序数据
        memberList.sortBy { it.signInStatus == "已签到" } // 确保初始数据已排序

// 更新适配器
        memberAdapter.notifyDataSetChanged()
        return view
    }

}
