package com.example.funclass2.Fragment.LoginActivityFragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.Observer
import com.example.funclass2.LoginActivity
import com.example.funclass2.R
import com.example.funclass2.databinding.FragmentRegBinding

class RegFragment : Fragment() {

    private var _binding: FragmentRegBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentRegBinding.inflate(inflater, container, false)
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
            if (state.isRegisterSuccess) {
                Toast.makeText(requireContext(), "注册成功", Toast.LENGTH_SHORT).show()
                loginActivity.switchViewPagerPage()
            }
            if (state.errorMessage != null) {
                Toast.makeText(requireContext(), state.errorMessage, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        })

        binding.back.setOnClickListener {
            loginActivity.switchViewPagerPage()
        }

        binding.button.setOnClickListener{
            val username = binding.usernameInputText.text.toString().trim()
            val password = binding.passwordInputText.text.toString().trim()
            val realName = binding.realNameInputText.text.toString().trim()
            val phone = binding.phoneInputText.text.toString().trim()
            val userRole = when (binding.radioGroup.checkedRadioButtonId) {
                R.id.radioButtonTeacher -> "2"
                R.id.radioButtonStudent -> "1"
                else -> ""
            }
            if (username.isNotEmpty() && password.isNotEmpty() && realName.isNotEmpty() && phone.isNotEmpty() && userRole.isNotEmpty()) {
                viewModel.register(username, password, realName, phone, userRole)
            }else{
                Toast.makeText(requireContext(), "请填写完整信息", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
