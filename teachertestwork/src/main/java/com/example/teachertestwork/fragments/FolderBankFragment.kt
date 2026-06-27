package com.example.teachertestwork.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.teachertestwork.R
import com.example.teachertestwork.adapters.ItemFolderAdapter
import com.example.teachertestwork.databinding.DialogBankBinding
import com.example.teachertestwork.databinding.FragmentQuestionBankBinding
import com.example.teachertestwork.pojo.BankInfo

class FolderBankFragment : Fragment() {
    private lateinit var binding: FragmentQuestionBankBinding
    private lateinit var list:MutableList<BankInfo>
    private lateinit var adapter: ItemFolderAdapter
    private var delete_flag = false
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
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

        return binding.root
    }

    private fun init(){
        list = mutableListOf(
            BankInfo("七年级语文上册",R.drawable.folder),
            BankInfo("七年级语文下册",R.drawable.folder),
            BankInfo("八年级语文上册",R.drawable.folder),
            BankInfo("八年级语文下册",R.drawable.folder),
            BankInfo("九年级语文上册",R.drawable.folder),
            BankInfo("九年级语文下册",R.drawable.folder),
            BankInfo("高一语文上册",R.drawable.folder),
            BankInfo("高一语文下册",R.drawable.folder),
            BankInfo("高二语文上册",R.drawable.folder),
            BankInfo("高二语文下册",R.drawable.folder),
        )

        adapter = ItemFolderAdapter(list,
            object : ItemFolderAdapter.LeftClickInterface{
                override fun leftClickMethod() {
                    super.leftClickMethod()
                    if(requireActivity()!=null){
                        requireActivity().supportFragmentManager.beginTransaction()
                            .replace(R.id.fragmentContainer,BankDetailsFragment())
                            .commit()
                    }
                }
            })
        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = GridLayoutManager(binding.root.context,5)
    }

    fun createDialog() {
        // 创建 AlertDialog.Builder
        val builder = AlertDialog.Builder(binding.root.context)
        builder.setTitle("请命名：")
        val dialogBinding = DialogBankBinding.inflate(layoutInflater,binding.root,false)
        dialogBinding.name.setText("文件夹")
        builder.setView(dialogBinding.root)
        // 设置确认和取消按钮
        builder.setPositiveButton("确定") { dialog, _ ->
            val name = dialogBinding.name.text.toString()
            // 处理用户输入
            list.add(BankInfo(name, com.example.teachertestwork.R.drawable.folder))
            adapter.updateList(list)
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