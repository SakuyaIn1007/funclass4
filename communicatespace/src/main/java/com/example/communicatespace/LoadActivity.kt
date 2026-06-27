package com.example.communicatespace

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.communicatespace.databinding.ActivityLoadBinding
import com.example.communicatespace.defItems.MyButton
import com.example.communicatespace.pojo.CommunicateInfo
import com.example.communicatespace.viewmodel.LoadViewModel
import org.jxxy.debug.common.data.PreferencesManager
import java.io.File
import java.io.IOException
import java.util.Date
class LoadActivity:BaseActivity() {
    private lateinit var mBinding: ActivityLoadBinding
    private lateinit var sent:MyButton
    private lateinit var contentEdit:EditText
    private lateinit var titleEdit:EditText
    private lateinit var communicateInfo:CommunicateInfo
    private lateinit var img:ImageView
    private lateinit var viewModel: LoadViewModel

    private var fileList= ArrayList<File>()
    private val PICK_IMAGE_REQUEST = 1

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
                    fileList.add(File(imagePath))
                    Log.e("LoadActivity", "Image path: $imagePath")
                } else {
                    Log.e("LoadActivity", "Failed to get image path")
                }
            }
        }
    }

    private fun getPathFromUri(uri: Uri): String? {
        var path: String? = null
        val fileName: String? = getFileName(uri)
        if (fileName != null) {
            val file = File(cacheDir, fileName)
            try {
                val inputStream = contentResolver.openInputStream(uri)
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
        val returnCursor = contentResolver.query(uri, null, null, null, null)
        if (returnCursor != null) {
            val nameIndex = returnCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            returnCursor.moveToFirst()
            name = returnCursor.getString(nameIndex)
            returnCursor.close()
        }
        return name
    }
    fun onImageSelected(imagePath: String) {
        fileList.add(File(imagePath))
        Log.e("LoadActivity", "Image path: $imagePath")
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = PreferencesManager(this)
        viewModel = ViewModelProvider(this, org.jxxy.debug.common.data.BaseViewModelFactory(prefs))
            .get(LoadViewModel::class.java)
        communicateInfo= CommunicateInfo("","","", Date())
        observeViewModel()
        init()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun observeViewModel() {
        viewModel.uploadResult.observe(this) { response ->
            if (response != null) {
                if (response.code == 200) {
                    Toast.makeText(this, "上传成功", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this, "上传失败", Toast.LENGTH_LONG).show()
                }
            }
        }
        viewModel.uploadError.observe(this) { error ->
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show()
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun init() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), 1)
        }
        mBinding = ActivityLoadBinding.inflate(layoutInflater)
        setContentView(mBinding.root)
        contentEdit=mBinding.edit
        titleEdit=mBinding.editText
        sent=mBinding.sent
        img=mBinding.pictureImg
        img.setOnClickListener {
            openImagePicker()
        }
        mBinding.cancel.setOnClickListener {
            goBack()
        }
        mBinding.groupRadio.setOnCheckedChangeListener { group, checkedId ->
            val radioButton = findViewById<RadioButton>(checkedId)
            communicateInfo.type=radioButton.text.toString()
        }
        titleEdit.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                communicateInfo.title = titleEdit.text.toString()
            }
        })
        contentEdit.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                communicateInfo.content= contentEdit.text.toString()
            }
        })
        sent.setOnClickListener {
            viewModel.uploadCommunication(communicateInfo, fileList)
            finish()
        }
    }

    fun goBack() {
        finish()
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (ev.action == MotionEvent.ACTION_DOWN) {
            val v = currentFocus
            if (isShouldHideInput(v, ev)) {
                hideSoftInput(v!!.windowToken)
            }
        }
        return super.dispatchTouchEvent(ev)
    }
    private fun isShouldHideInput(v: View?, event: MotionEvent): Boolean {
        if (v != null && v is EditText) {
            val l = intArrayOf(0, 0)
            v.getLocationInWindow(l)
            val left = l[0]
            val top = l[1]
            val bottom = top + v.getHeight()
            val right = (left
                    + v.getWidth())
            return if (event.x > left && event.x < right && event.y > top && event.y < bottom) {
                false
            } else {
                true
            }
        }
        return false
    }
    private fun hideSoftInput(token: android.os.IBinder?) {
        if (token != null) {
            val im = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            im.hideSoftInputFromWindow(
                token,
                InputMethodManager.HIDE_NOT_ALWAYS
            )
        }
    }


}
