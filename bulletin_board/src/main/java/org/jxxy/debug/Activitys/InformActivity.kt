package org.jxxy.debug.Activitys

import InformationAdapter
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.FrameLayout
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.jxxy.debug.Entity.Notice
import org.jxxy.debug.Fragments.InformRightFragment
import org.jxxy.debug.R
import org.jxxy.debug.common.data.PreferencesManager
import org.jxxy.debug.databinding.ActivityMainInformBinding
import org.jxxy.debug.defItems.CustomSpinner
import org.jxxy.debug.viewmodel.InformViewModel

class InformActivity : BaseActivity(), AdapterView.OnItemSelectedListener {
    private lateinit var binding: ActivityMainInformBinding
    private lateinit var recyclerView: RecyclerView
    private lateinit var spinner: CustomSpinner
    private lateinit var frameLayout: FrameLayout
    private lateinit var adapter: InformationAdapter
    private lateinit var fragment: InformRightFragment
    private lateinit var viewModel: InformViewModel
    private val noticeMap = mutableMapOf<String, MutableList<Notice>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainInformBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = PreferencesManager(this)
        viewModel = ViewModelProvider(this, org.jxxy.debug.common.data.BaseViewModelFactory(prefs))
            .get(InformViewModel::class.java)

        recyclerView = binding.rec1
        spinner = binding.spinner
        frameLayout = binding.fra2
        fragment = InformRightFragment()
        supportFragmentManager.beginTransaction().replace(R.id.fra2, fragment).commit()
        recyclerView.layoutManager = LinearLayoutManager(this)

        val itemClickListener: (Notice) -> Unit = { selectedInfo ->
            fragment.updateUI(selectedInfo)
        }
        adapter = InformationAdapter(emptyList(), itemClickListener)
        recyclerView.adapter = adapter

        val spinnerAdapter = ArrayAdapter(
            this,
            R.layout.spinner_item,
            resources.getStringArray(R.array.spinner_board_options)
        ).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        spinner.adapter = spinnerAdapter

        binding.back.setOnClickListener { finish() }

        val sharedPreferences =
            binding.root.context.getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
        val userRole = sharedPreferences.getString("userRole", "0")
        if (userRole.equals("2")) {
            binding.root.setBackgroundColor(Color.parseColor("#f7ebda"))
            binding.plus.alpha = 1.0F
            binding.plus.isClickable = true
        }
        binding.plus.setOnClickListener {
            val intent = Intent(binding.root.context, LoadInformActivity::class.java)
            startActivity(intent)
        }

        observeViewModel()
        viewModel.fetchNotices()
    }

    private fun observeViewModel() {
        viewModel.noticesLoaded.observe(this) { (allList, map) ->
            noticeMap.clear()
            for ((key, value) in map) {
                noticeMap[key] = value.toMutableList()
            }
            adapter.updateData(allList)
            spinner.onItemSelectedListener = this@InformActivity
        }
    }

    override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
        val selectedKey = parent.getItemAtPosition(position).toString()
        val selectedList = if (selectedKey.equals("全部通知")) {
            noticeMap.values.flatten()
        } else {
            noticeMap[selectedKey] ?: emptyList()
        }
        Log.e("???", "onItemSelected: $selectedList")
        adapter.updateData(selectedList)
    }

    override fun onNothingSelected(parent: AdapterView<*>) {
    }
}
