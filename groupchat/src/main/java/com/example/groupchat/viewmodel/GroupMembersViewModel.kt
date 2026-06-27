package com.example.groupchat.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.groupchat.Member
import com.example.groupchat.R
import org.jxxy.debug.common.base.BaseViewModel

class GroupMembersViewModel : BaseViewModel() {

    private val _members = MutableLiveData<List<Member>>()
    val members: LiveData<List<Member>> = _members

    fun loadMembers() {
        _members.value = getDefaultMembers()
    }

    private fun getDefaultMembers(): List<Member> {
        return listOf(
            Member("刘三", R.drawable.stu1),
            Member("李四", R.drawable.stu2),
            Member("王五", R.drawable.stu3),
            Member("赵六", R.drawable.stu4),
            Member("钱七", R.drawable.stu5),
            Member("李明华", R.drawable.stu6),
            Member("刘婉儿", R.drawable.stu7),
            Member("王伟杰", R.drawable.stu8),
            Member("刘静芳", R.drawable.stu9),
            Member("陈志强", R.drawable.stu1),
            Member("杨丽娜", R.drawable.stu2),
            Member("赵磊", R.drawable.stu3),
            Member("吴婷婷", R.drawable.stu4),
            Member("黄晓峰", R.drawable.stu5),
            Member("周小雪", R.drawable.stu6),
            Member("徐宇航", R.drawable.stu7),
            Member("萧许梦婷", R.drawable.stu8),
            Member("郑浩然", R.drawable.stu9),
            Member("冯晓红", R.drawable.stu9),
            Member("吕佳俊", R.drawable.stu1),
            Member("潘雪莉", R.drawable.stu2),
            Member("何文博", R.drawable.stu3),
            Member("朱佳敏", R.drawable.stu4),
            Member("魏子轩", R.drawable.stu5),
            Member("宋佳琪", R.drawable.stu6),
            Member("朱天宇", R.drawable.stu7),
            Member("刘雅婷", R.drawable.stu8),
            Member("林浩杰", R.drawable.stu9),
            Member("罗丽丽", R.drawable.stu1),
            Member("陈凯旋", R.drawable.stu2),
            Member("邬子轩", R.drawable.stu3),
            Member("李佳敏", R.drawable.stu4),
            Member("孙志鹏", R.drawable.stu5)
        )
    }
}
