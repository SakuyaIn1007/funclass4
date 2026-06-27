package com.example.bookresources

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.recyclerview.widget.GridLayoutManager
import com.example.bookresources.adapter.BookResourcesAdapter
import com.example.bookresources.databinding.BookResourcesLayoutBinding
import com.example.bookresources.pojo.BookInfo

class BookResourcesActivity:BaseActivity() {
    private lateinit var binding:BookResourcesLayoutBinding
    private lateinit var list:MutableList<BookInfo>
    private lateinit var adapter:BookResourcesAdapter
    private lateinit var bookInfoList1:MutableList<BookInfo>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = BookResourcesLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backup.setOnClickListener {
            finish()
        }

        init()
        adapterInit()

        setupCategorySelector()


    }
    private fun init(){
        list = mutableListOf(
            BookInfo(R.drawable.inform1,"语文书教材","语文"),
            BookInfo(R.drawable.inform2,"数学书教材","数学"),
            BookInfo(R.drawable.inform3,"英语书教材","英语"),
            BookInfo(R.drawable.inform4,"化学教材","化学"),
            BookInfo(R.drawable.inform5,"物理教材","物理"),
            BookInfo(R.drawable.inform6,"练习册","练习册"),
        )

        bookInfoList1=list.toMutableList()
    }
    private fun adapterInit(){
        adapter= BookResourcesAdapter(bookInfoList1)
        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = GridLayoutManager(binding.root.context,5)
    }

    private fun setupCategorySelector() {
        val categories = listOf("全部", "语文", "数学", "英语","物理","化学","练习册")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        binding.categorySpinner.adapter = adapter
        binding.categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedCategory = categories[position]
                filterGamesByCategory(selectedCategory)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {

            }
        }
    }

    private fun filterGamesByCategory(category: String) {
        bookInfoList1.clear()
        if (category == "全部") {
            bookInfoList1.addAll(list)
        } else {
            bookInfoList1.addAll(list.filter { it.category == category })
        }
        adapter.notifyDataSetChanged()
    }
}