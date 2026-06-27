package com.example.bookresources

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.lifecycle.ViewModelProvider
import com.example.bookresources.databinding.PdfshowBinding
import com.example.bookresources.viewmodel.PdfViewModel
import com.github.barteksc.pdfviewer.util.FitPolicy
import org.jxxy.debug.common.data.PreferencesManager
import java.io.File

class PDFShowActivity : BaseWhiteActivity() {
    private lateinit var binding: PdfshowBinding
    private lateinit var viewModel: PdfViewModel

    companion object {
        private const val PDF_URL =
            "https://oss-bucket-debug.oss-cn-hangzhou.aliyuncs.com/pdf/%E4%BA%BA%E6%95%99%E7%89%88%E8%AF%AD%E6%96%87%E4%B8%83%E5%B9%B4%E7%BA%A7%E4%B8%8B%E5%86%8C.pdf"
        private const val FILE_NAME = "downloaded.pdf"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = PdfshowBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = PreferencesManager(this)
        viewModel = ViewModelProvider(this, org.jxxy.debug.common.data.BaseViewModelFactory(prefs))
            .get(PdfViewModel::class.java)

        observeViewModel()
        viewModel.downloadPdf(this, PDF_URL, FILE_NAME)

        binding.pdfView.setOnClickListener {
            binding.pdfStatusBar.statusBar.visibility =
                if (binding.pdfStatusBar.statusBar.visibility == View.VISIBLE){
                    View.GONE
                } else{
                    View.VISIBLE
                }
        }

        binding.pdfStatusBar.backup.setOnClickListener {
            finish()
        }
    }

    private fun observeViewModel() {
        viewModel.downloadComplete.observe(this) { success ->
            if (success) {
                val pdfFile = File(filesDir, FILE_NAME)
                if (pdfFile.exists()) {
                    Log.i("PDFShowActivity", "Loading PDF from ${pdfFile.absolutePath}")
                    binding.pdfView.fromFile(pdfFile)
                        .enableSwipe(true)
                        .swipeHorizontal(true)
                        .enableDoubletap(true)
                        .defaultPage(7)
                        .pageSnap(true)
                        .enableAnnotationRendering(true)
                        .pageFitPolicy(FitPolicy.BOTH)
                        .spacing(5)
                        .load()
                } else {
                    Log.e("PDFShowActivity", "PDF file does not exist at ${pdfFile.absolutePath}")
                }
            }
        }

        viewModel.error.observe(this) { errorMsg ->
            if (errorMsg != null) {
                Log.e("PDFShowActivity", errorMsg)
            }
        }
    }
}
