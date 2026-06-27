package com.example.teachertestwork

import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.teachertestwork.adapters.ClassificationAdapter
import com.example.teachertestwork.databinding.ActivityTeacherTestworkBinding
import com.example.teachertestwork.fragments.CreateFragment
import com.example.teachertestwork.fragments.GradingFragment
import com.example.teachertestwork.fragments.FolderBankFragment
import com.example.teachertestwork.fragments.UpLoadFragment
import com.example.teachertestwork.pojo.HomeworkItem

class TeacherTestworkActivity : BaseActivity(), ClassificationAdapter.OnItemClickListener {

    private lateinit var binding: ActivityTeacherTestworkBinding
    private var teacherId:Int=0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=ActivityTeacherTestworkBinding.inflate(layoutInflater)
        setContentView(binding.root)

        teacherId = intent.getIntExtra("userId", 0)

        binding.ivTestworkback.setOnClickListener { finish() }

        val items = listOf(
            //HomeworkItem(R.drawable.app_iocn_myhomework, "发布作业/考试"),
            HomeworkItem(R.drawable.app_iocn_res, "上传题目"),
            HomeworkItem(R.drawable.app_iocn_test, "批改作业/考试"),
            HomeworkItem(R.drawable.app_iocn_manager, "我的题库"),
        )

        val adapter = ClassificationAdapter(items, this)
        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = LinearLayoutManager(this)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, CreateFragment())
                .commit()
        }
    }

    override fun onItemClick(item: HomeworkItem) {  // 修改这里，参数类型改为 HomeworkItem
        val fragment = when (item.name) {  // 使用 item.name 获取名称
            //"发布作业/考试" -> CreateFragment()
            "上传题目" -> UpLoadFragment()
            "批改作业/考试" -> GradingFragment()
            "我的题库"-> FolderBankFragment()
            else -> null
        }
        fragment?.let {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, it)
                .commit()
        }
    }

}