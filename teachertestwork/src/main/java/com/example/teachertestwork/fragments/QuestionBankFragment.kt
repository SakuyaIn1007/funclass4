package com.example.teachertestwork.fragments

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.teachertestwork.BankDetailsActivity
import com.example.teachertestwork.adapters.ItemFolderAdapter
import com.example.teachertestwork.databinding.DialogBankBinding
import com.example.teachertestwork.databinding.FragmentQuestionBankBinding
import com.example.teachertestwork.pojo.BankInfo


class QuestionBankFragment(

) : Fragment() {
    private lateinit var binding: FragmentQuestionBankBinding
    private lateinit var bankList: MutableList<BankInfo>
    private lateinit var adapter: ItemFolderAdapter
    private var delete_flag = false
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentQuestionBankBinding.inflate(inflater, container, false)

        init()

        binding.add.setOnClickListener {
            createDialog()
        }
        binding.delete.setOnClickListener {
            if(delete_flag){
                delete_flag = false
                adapter.updateDeleteFlag(delete_flag)
            }else{
                delete_flag = true
                adapter.updateDeleteFlag(delete_flag)
            }
        }

        adapter = ItemFolderAdapter(bankList, object : ItemFolderAdapter.LeftClickInterface {
            override fun leftClickMethod() {
                super.leftClickMethod()
                val intent = Intent(binding.root.context, BankDetailsActivity::class.java)
                startActivity(intent)
            }
        })
        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = GridLayoutManager(binding.root.context, 7)

        return binding.root
    }

    private fun init() {
        bankList = mutableListOf(
            BankInfo("题库1", com.example.teachertestwork.R.drawable.question_back),
            BankInfo("题库2", com.example.teachertestwork.R.drawable.question_back),
            BankInfo("题库3", com.example.teachertestwork.R.drawable.question_back),
            BankInfo("题库4", com.example.teachertestwork.R.drawable.question_back),
            BankInfo("题库5", com.example.teachertestwork.R.drawable.question_back),
            BankInfo("题库6", com.example.teachertestwork.R.drawable.question_back),
            BankInfo("题库7", com.example.teachertestwork.R.drawable.question_back),
            BankInfo("题库8", com.example.teachertestwork.R.drawable.question_back),
        )
    }

    fun createDialog() {
        // 创建 AlertDialog.Builder
        val builder = AlertDialog.Builder(binding.root.context)
        builder.setTitle("请命名：")
        val dialogBinding = DialogBankBinding.inflate(layoutInflater,binding.root,false)
        dialogBinding.name.setText("题库")
        builder.setView(dialogBinding.root)
        // 设置确认和取消按钮
        builder.setPositiveButton("确定") { dialog, _ ->
            val name = dialogBinding.name.text.toString()
            // 处理用户输入
            bankList.add(BankInfo(name, com.example.teachertestwork.R.drawable.question_back))
            adapter.updateList(bankList)
        }
        builder.setNegativeButton("取消") { dialog, _ ->
            dialog.cancel()
        }
        // 创建并显示对话框
        val dialog = builder.create()
        dialog.show()

        // 设置对话框宽度和高度
        dialog?.window?.let { window ->
            val layoutParams = window.attributes
            layoutParams.width =
                (binding.root.resources.displayMetrics.widthPixels * 0.3).toInt()
            layoutParams.height =
                (binding.root.resources.displayMetrics.heightPixels * 0.25).toInt()
            window.attributes = layoutParams
        }
    }
}