package com.example.testwork.adapters

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.testwork.R
import com.example.testwork.databinding.ItemImgBinding
import java.io.File
import java.io.FileOutputStream

class ImgAddAdapter(
    private var list: MutableList<Uri?>?,
    private val context: Context,
    private val listener: OnImagePickerListener
) : RecyclerView.Adapter<ImgAddAdapter.ViewHolder>() {

    init {
        if (list == null) {
            list = mutableListOf(drawableToUri(context,R.drawable.click_upload_img))
        } else {
            list!!.add(drawableToUri(context,R.drawable.click_upload_img))
        }
    }
    //int转换为uri
    private fun drawableToBitmap(drawable: Drawable): Bitmap {
        return if (drawable is BitmapDrawable) {
            drawable.bitmap
        } else {
            // Create a bitmap with the same dimensions as the drawable
            val bitmap = Bitmap.createBitmap(drawable.intrinsicWidth, drawable.intrinsicHeight, Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bitmap
        }
    }
    private fun bitmapToUri(context: Context, bitmap: Bitmap): Uri? {
        // Create a temporary file
        val file = File(context.cacheDir, "temp_image.png")
        try {
            FileOutputStream(file).use { outputStream ->
                // Compress the bitmap to the output stream
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                outputStream.flush()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
        // Return the Uri for the temporary file
        return Uri.fromFile(file)
    }
    private fun drawableToUri(context: Context, drawableResId: Int): Uri? {
        val drawable = ContextCompat.getDrawable(context, drawableResId) ?: return null
        val bitmap = drawableToBitmap(drawable)
        return bitmapToUri(context, bitmap)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemImgBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = list!!.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val img = list!!.get(position)
        if ((position + 1) == list!!.size) {
            val binding = holder.getBinding()
            binding.img.setOnClickListener {
                // Notify the fragment to open the image picker
                listener.openImagePicker()
            }
        }
        holder.bind(img)
    }
    fun updateImageUri(uri: Uri) {
        list!!.add((list!!.size-1),uri)
        Log.e("???", "updateImageUri: $list", )
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: ItemImgBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(img: Uri?) {
            binding.img.setImageURI(img)
        }
        fun getBinding(): ItemImgBinding {
            return binding
        }
    }

    interface OnImagePickerListener {
        fun openImagePicker()
    }
}
