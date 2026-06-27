package com.example.thelesson.fragment

import ClassInfo
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.thelesson.adapter.TeacherClassAdapter
import com.example.thelesson.databinding.FragmentFirstBinding
import com.example.thelesson.viewmodel.FirstViewModel
import org.jxxy.debug.common.data.PreferencesManager

class FirstFragment (
    private val clinkEvent:ClinkEvent
): Fragment(),TeacherClassAdapter.OnItemClickListener {

    private lateinit var teacherClassAdapter: TeacherClassAdapter

    private var _binding: FragmentFirstBinding? = null

    private val binding get() = _binding!!

    private lateinit var viewModel: FirstViewModel

    private val teacherClassList = mutableListOf<ClassInfo>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentFirstBinding.inflate(inflater, container, false)
        val view = binding.root

        val prefs = PreferencesManager(requireContext())
        viewModel = ViewModelProvider(this, org.jxxy.debug.common.data.BaseViewModelFactory(prefs))
            .get(FirstViewModel::class.java)

        myClassTableSetup()

        viewModel.teacherClassList.observe(viewLifecycleOwner) { classList ->
            teacherClassList.clear()
            teacherClassList.addAll(classList)
            teacherClassAdapter.notifyDataSetChanged()
        }

        viewModel.loadTimeTable()

        return view
    }

    private fun myClassTableSetup(){
        binding.rvTeacherClass.layoutManager = LinearLayoutManager(requireContext())
        teacherClassAdapter = TeacherClassAdapter(requireContext(), teacherClassList, this)
        binding.rvTeacherClass.adapter = teacherClassAdapter
    }

    override fun onItemClick(classInfo: ClassInfo) {
        println(classInfo)
        clinkEvent.clinkModule(classInfo)
    }

    interface ClinkEvent{
        fun clinkModule(classInfo:ClassInfo);
    }

}