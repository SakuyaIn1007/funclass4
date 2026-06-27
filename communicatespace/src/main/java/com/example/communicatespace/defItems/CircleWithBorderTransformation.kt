package com.example.communicatespace.defItems
// CircleWithBorderTransformation.kt

import android.graphics.*
import androidx.annotation.NonNull
import com.bumptech.glide.load.engine.bitmap_recycle.BitmapPool
import com.bumptech.glide.load.resource.bitmap.BitmapTransformation
import java.security.MessageDigest

class CircleWithBorderTransformation(private val borderWidth: Float, private val borderColor: Int) : BitmapTransformation() {

    override fun updateDiskCacheKey(@NonNull messageDigest: MessageDigest) {
        messageDigest.update("circle_with_border".toByteArray())
    }

    override fun transform(
        @NonNull pool: BitmapPool,
        @NonNull toTransform: Bitmap,
        outWidth: Int,
        outHeight: Int
    ): Bitmap {
        val size = Math.min(toTransform.width, toTransform.height)
        val x = (toTransform.width - size) / 2
        val y = (toTransform.height - size) / 2

        val squared = Bitmap.createBitmap(toTransform, x, y, size, size)

        val result = pool.get(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        val paint = Paint()
        paint.isAntiAlias = true

        val r = size / 2f
        canvas.drawCircle(r, r, r, paint)

        // Create a circular bitmap with transparent background
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(squared, 0f, 0f, paint)
        paint.xfermode = null

        // Draw the border
        paint.color = borderColor
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = borderWidth
        canvas.drawCircle(r, r, r - borderWidth / 2, paint)

        return result
    }
}
