package com.example.communicatespace.Fragment

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.DialogFragment
import com.example.communicatespace.LoadActivity
import com.example.communicatespace.R
import java.io.File
import java.io.IOException

class ImagePickerDialogFragment : DialogFragment() {

    private val PICK_IMAGE_REQUEST = 1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_image_picker_dialog, container, false)
        val pickImageButton: Button = view.findViewById(R.id.pick_image_button)
        pickImageButton.setOnClickListener {
            openImagePicker()
        }
        return view
    }

    private fun openImagePicker() {
        val intent = Intent()
        intent.type = "image/*"
        intent.action = Intent.ACTION_GET_CONTENT
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null && data.data != null) {
            val uri: Uri? = data.data
            uri?.let {
                val imagePath = getPathFromUri(it)
                if (imagePath != null) {
                    // 将图片路径传递回 Activity
                    (activity as? LoadActivity)?.onImageSelected(imagePath)
                } else {
                    Log.e("ImagePickerDialog", "Failed to get image path")
                }
                dismiss()
            }
        }
    }

    private fun getPathFromUri(uri: Uri): String? {
        var path: String? = null
        val fileName: String? = getFileName(uri)
        if (fileName != null) {
            val file = File(requireContext().cacheDir, fileName)
            try {
                val inputStream = requireContext().contentResolver.openInputStream(uri)
                val outputStream = file.outputStream()
                inputStream?.copyTo(outputStream)
                inputStream?.close()
                outputStream.close()
                path = file.absolutePath
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
        return path
    }

    private fun getFileName(uri: Uri): String? {
        var name: String? = null
        val returnCursor = requireContext().contentResolver.query(uri, null, null, null, null)
        if (returnCursor != null) {
            val nameIndex = returnCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            returnCursor.moveToFirst()
            name = returnCursor.getString(nameIndex)
            returnCursor.close()
        }
        return name
    }
}
