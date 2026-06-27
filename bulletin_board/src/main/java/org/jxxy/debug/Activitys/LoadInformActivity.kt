package org.jxxy.debug.Activitys

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.RadioButton
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import org.jxxy.debug.Entity.LoadInformationData
import org.jxxy.debug.common.data.PreferencesManager
import org.jxxy.debug.databinding.ActivityInformLoadBinding
import org.jxxy.debug.viewmodel.LoadInformViewModel
import java.util.Date

class LoadInformActivity: BaseActivity(){
    private lateinit var binding:ActivityInformLoadBinding
    private lateinit var information: LoadInformationData
    private var list= mutableListOf<String>()
    private lateinit var viewModel: LoadInformViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        information= LoadInformationData(0,"","",Date(),list,0)
        super.onCreate(savedInstanceState)

        val prefs = PreferencesManager(this)
        viewModel = ViewModelProvider(this, org.jxxy.debug.common.data.BaseViewModelFactory(prefs))
            .get(LoadInformViewModel::class.java)

        binding= ActivityInformLoadBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.cancel.setOnClickListener { finish() }

        binding.editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                information.noticeTitle = binding.editText.text.toString()
            }
        })
        binding.edit.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                information.message= binding.edit.text.toString()
            }
        })
        observeViewModel()
        viewModel.fetchClasses()
        binding.groupRadio.setOnCheckedChangeListener { group, checkedId ->
            val radioButton = findViewById<RadioButton>(checkedId)
            when(radioButton.text){
                "活动通知"->information.noticeType=2
                "学习任务"->information.noticeType=1
                "表彰"->information.noticeType=3
            }
        }
        binding.sent.setOnClickListener{
            viewModel.uploadNotice(information)
            finish()
        }
    }

    private fun observeViewModel() {
        viewModel.uploadResult.observe(this) { response ->
            if (response != null && response.code == 200) {
                Toast.makeText(this, "上传成功", Toast.LENGTH_LONG).show()
            }
        }
        viewModel.uploadError.observe(this) { error ->
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show()
                Log.e("Loadresponse", error)
            }
        }
    }
}
