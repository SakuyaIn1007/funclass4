package com.example.clock.fragment

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.clock.databinding.FragmentCountdownBinding
import com.example.clock.viewmodel.ClockViewModel

class CountdownFragment : Fragment() {
    private lateinit var binding: FragmentCountdownBinding
    private lateinit var viewModel: ClockViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentCountdownBinding.inflate(inflater, container, false)
        viewModel = ViewModelProvider(requireActivity())[ClockViewModel::class.java]

        bindButtonActions()
        observeViewModel()

        return binding.root
    }

    private fun bindButtonActions() {
        binding.stopTime.setOnClickListener {
            if (viewModel.isRunning.value == true) {
                viewModel.stopCountdown()
            } else {
                viewModel.stopStopwatch()
            }
        }

        binding.jishi.setOnClickListener {
            viewModel.startStopwatch()
        }

        binding.reset.setOnClickListener {
            viewModel.resetStopwatch()
        }
    }

    private fun observeViewModel() {
        viewModel.countdownText.observe(viewLifecycleOwner) { text ->
            binding.textCountdown.text = text
        }
        viewModel.isBreak.observe(viewLifecycleOwner) { isBreak ->
            if (isBreak) {
                binding.textCountdown.setTextColor(Color.GRAY)
            } else {
                binding.textCountdown.setTextColor(
                    resources.getColor(com.example.clock.R.color.red1, null)
                )
            }
        }
    }
}
