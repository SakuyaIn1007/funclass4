package com.example.funclass2.Fragment.LoginActivityFragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.Observer
import com.example.funclass2.LoginActivity
import com.example.funclass2.databinding.FragmentLoginBinding

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val loginActivity = requireActivity() as LoginActivity
        val viewModel = loginActivity.viewModel

        viewModel.uiState.observe(viewLifecycleOwner, Observer { state ->
            if (state.errorMessage != null) {
                Toast.makeText(requireContext(), state.errorMessage, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        })

        binding.reg.setOnClickListener {
            viewModel.switchPage()
            loginActivity.switchViewPagerPage()
        }

        binding.back.setOnClickListener {
            loginActivity.goBack()
        }

        binding.button.setOnClickListener{
            val username = binding.usernameInputText.text.toString()
            val password = binding.passwordInputText.text.toString()
            viewModel.login(username, password)
        }
    }
}
