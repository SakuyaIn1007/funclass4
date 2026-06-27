package com.example.teachertestwork.fragments

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.teachertestwork.databinding.FragmentUpLoadBinding
import com.example.teachertestwork.viewmodel.UpLoadViewModel
import com.example.teachertestwork.viewmodel.UploadState
import kotlinx.coroutines.launch
import org.json.JSONObject


class UpLoadFragment : Fragment() {

    private var _binding: FragmentUpLoadBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: UpLoadViewModel

    companion object {
        private const val REQUEST_IMAGE_CAPTURE = 1
        private const val REQUEST_PERMISSIONS = 100
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentUpLoadBinding.inflate(inflater, container, false)

        viewModel = ViewModelProvider(this)[UpLoadViewModel::class.java]

        setupSpinners()

        observeUploadResult()

        binding.orcButton.setOnClickListener {
            ocrClickEvent()
        }

        binding.ivPostQuestion.setOnClickListener {
            submitQuestion()
        }

        return binding.root
    }

    private fun setupSpinners() {
        val courseTypes = arrayOf(
            "语文", "数学", "英语", "政治", "历史", "地理",
            "物理", "化学", "生物", "技术", "其他"
        )
        val courseTypeAdapter =
            ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, courseTypes)
        binding.spinnerCourseType.adapter = courseTypeAdapter

        val showTypes = arrayOf("单选题", "多选题", "判断题", "简答题")
        val showTypeAdapter =
            ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, showTypes)
        binding.spinnerShowType.adapter = showTypeAdapter
    }

    private fun observeUploadResult() {
        viewModel.uploadResult.observe(viewLifecycleOwner) { state ->
            when (state) {
                is UploadState.Success -> {
                    showAlertDialog(state.message, true)
                }
                is UploadState.Error -> {
                    showAlertDialog(state.message, false)
                }
            }
        }
    }

    private fun submitQuestion() {
        val content = binding.etContent.text.toString()
        val chooses = binding.etChooses.text.toString()
        val answers = binding.etAnswers.text.toString()
        val courseType = binding.spinnerCourseType.selectedItemPosition + 1
        val showType = binding.spinnerShowType.selectedItemPosition + 1
        val publishTeacherId = 2

        val json = JSONObject().apply {
            put("content", content)
            put("chooses", chooses.split(",").map { it.trim() })
            put("answers", answers.split(",").map { it.trim() })
            put("courseType", courseType)
            put("showType", showType)
            put("publishTeacherId", publishTeacherId)
        }

        viewModel.uploadQuestion(json)
    }

    private fun showAlertDialog(message: String, isSuccess: Boolean) {
        activity?.runOnUiThread {
            AlertDialog.Builder(requireContext())
                .setMessage(message)
                .setPositiveButton("确定") { dialog, _ ->
                    dialog.dismiss()
                    if (isSuccess) {
                        binding.etContent.text.clear()
                        binding.etChooses.text.clear()
                        binding.etAnswers.text.clear()
                    }
                }
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun ocrClickEvent() {
        if (ContextCompat.checkSelfPermission(binding.root.context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(binding.root.context, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(binding.root.context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ),
                REQUEST_PERMISSIONS
            )
        }

        val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            startActivityForResult(this, REQUEST_IMAGE_CAPTURE)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_PERMISSIONS) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                ocrClickEvent()
            } else {
                Toast.makeText(binding.root.context, "Permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == -1) {
            Log.e("???", "onActivityResult: ")

            binding.etContent.setText("下列文学文化常识有误的一项是()")
            binding.etChooses.setText("鲁迅的《朝花夕拾》原名《旧事重提》，记叙了他童年的生活和求学的历程，追述那些难以忘怀的事，抒发了对往日亲友和师长的思念之情，同时对反动、守旧势力进行了抨击和讽刺。,我国古代科举制中有\"连中三元\"的说法，\"三元\"分别指乡试、会试、殿试的第一名,即\"解元\"\"会元\"\"状元\"，接连在乡试、会试、殿试中考第一名，称为\"连中三元\"。,《童年》《在人间》《我的大学》都是高尔基以自身经历为原型创作的自传体小说。,《木兰诗》选自宋代郭茂倩编的《乐府诗集》，这是汉代的一首乐府民歌。")
            binding.etAnswers.setText("D")
        }
    }

}
