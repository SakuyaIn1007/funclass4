package com.example.bookresources.utils

import android.content.Context
import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream

object PdfDownloader {
    private const val TAG = "PdfDownloader"

    fun downloadPdf(context: Context, pdfUrl: String, fileName: String, onComplete: () -> Unit) {
        val pdfFile = File(context.filesDir, fileName)

        if (pdfFile.exists()) {
            Log.i(TAG, "File already exists at ${pdfFile.absolutePath}")
            // 文件已存在，直接调用回调
            onComplete()
            return
        }

        Log.i(TAG, "Downloading PDF from $pdfUrl")

        val client = OkHttpClient()
        val request = Request.Builder().url(pdfUrl).build()

        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                Log.e(TAG, "Failed to download PDF", e)
            }

            override fun onResponse(call: okhttp3.Call, response: Response) {
                if (!response.isSuccessful) {
                    Log.e(TAG, "Unexpected code $response")
                    return
                }

                try {
                    response.body?.byteStream()?.use { inputStream ->
                        FileOutputStream(pdfFile).use { outputStream ->
                            val buffer = ByteArray(4096)
                            var bytesRead: Int
                            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                                outputStream.write(buffer, 0, bytesRead)
                            }
                            Log.i(TAG, "PDF downloaded to ${pdfFile.absolutePath}")
                            // 下载完成后调用回调
                            onComplete()
                        }
                    }
                } catch (e: IOException) {
                    Log.e(TAG, "Error writing file", e)
                }
            }
        })
    }
}
