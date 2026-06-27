package com.example.thelesson

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.IBinder
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.thelesson.databinding.ActivityPreviewLoadBinding
import com.example.thelesson.defItems.MyButton
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class LoadPreviewActivity:BaseActivity() {
    private lateinit var mBinding:ActivityPreviewLoadBinding
    private lateinit var sent: MyButton
    private lateinit var contentEdit: EditText
    private lateinit var titleEdit: EditText
    private lateinit var img: ImageView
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
                try {
                    val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, it)
                    img.setImageBitmap(bitmap)

                    // 将图片保存到公共图片目录
                    val fileName = getFileName(it) ?: "temp_image"
                    val file = File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), fileName)
                    val outputStream = FileOutputStream(file)
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                    outputStream.close()

                    // 添加到文件列表
                    fileList.add(file)
                    Log.e("LoadActivity", "Image path: ${file.absolutePath}")

                    // 触发媒体扫描
                    scanFile(file)
                } catch (e: IOException) {
                    e.printStackTrace()
                    Log.e("LoadActivity", "Failed to process image")
                }
            }
        }
    }
    private fun scanFile(file: File) {
        MediaScannerConnection.scanFile(
            this,
            arrayOf(file.absolutePath),
            null
        ) { path, uri ->
            Log.i("LoadActivity", "Scanned $path:")
            Log.i("LoadActivity", "-> Uri = $uri")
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
        returnCursor?.use {
            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            it.moveToFirst()
            name = it.getString(nameIndex)
        }
        return name
    }
    fun onImageSelected(imagePath: String) {
        fileList.add(File(imagePath))
        Log.e("LoadActivity", "Image path: $imagePath")
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        init()
    }

    private fun init() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), 1)
        }
        mBinding = ActivityPreviewLoadBinding.inflate(layoutInflater)
        setContentView(mBinding.root)
        contentEdit=mBinding.edit
        titleEdit=mBinding.editText
        sent=mBinding.sent
        img=mBinding.pictureImg
        mBinding.pictureBtn.setOnClickListener {
            openImagePicker()
            //val dialog = ImagePickerDialogFragment()
            // dialog.show(supportFragmentManager, "ImagePickerDialog")
        }
        titleEdit.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // 在文本改变之前执行的操作
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // 当文本改变时执行的操作
                // 更新 TextView 的文本为 EditText 的文本
            }

            override fun afterTextChanged(s: Editable?) {

            }
        })
        contentEdit.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })
        sent.setOnClickListener {
            finish()
        }
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (ev.action == MotionEvent.ACTION_DOWN) {
            // 获得当前得到焦点的View，一般情况下就是EditText（特殊情况就是轨迹求或者实体案件会移动焦点）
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
                // 点击EditText的事件，忽略它。
                false
            } else {
                true
            }
        }
        // 如果焦点不是EditText则忽略，这个发生在视图刚绘制完，第一个焦点不在EditView上，和用户用轨迹球选择其他的焦点
        return false
    }
    private fun hideSoftInput(token: IBinder?) {
        if (token != null) {
            val im = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            im.hideSoftInputFromWindow(
                token,
                InputMethodManager.HIDE_NOT_ALWAYS
            )
        }
    }

}