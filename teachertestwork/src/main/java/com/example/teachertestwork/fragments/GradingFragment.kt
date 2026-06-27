package com.example.teachertestwork.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.teachertestwork.adapters.GradingAdapter
import com.example.teachertestwork.databinding.FragmentGradingBinding
import com.example.teachertestwork.viewmodel.GradingViewModel

class GradingFragment : Fragment() {

    private var _binding: FragmentGradingBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: GradingViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentGradingBinding.inflate(inflater, container, false)

        viewModel = ViewModelProvider(this)[GradingViewModel::class.java]

        observeStudents()

        val sharedPreferences =
            binding.root.context.getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
        val token = sharedPreferences.getString("token", null) ?: ""
        viewModel.fetchTestDetails(null, token)

        binding.ivFetch.setOnClickListener {
            val testId = binding.etTestId.text.toString().trim()
            if (testId.isNotEmpty()) {
                viewModel.fetchTestDetails(testId, token)
            } else {
                viewModel.fetchTestDetails(null, token)
            }
        }

        binding.rvGrading.layoutManager = LinearLayoutManager(requireContext())

        return binding.root
    }

    private fun observeStudents() {
        viewModel.students.observe(viewLifecycleOwner) { studentList ->
            binding.rvGrading.adapter = GradingAdapter(studentList)
        }
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            if (isLoading) {
                Toast.makeText(requireContext(), "加载中...", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
