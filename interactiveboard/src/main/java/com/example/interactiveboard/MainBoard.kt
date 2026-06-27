package com.example.interactiveboard

import android.animation.ObjectAnimator
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import com.example.interactiveboard.databinding.ActivityMainBoardBinding

class MainBoard : BaseActivity(), InfiniteCanvasView.OnModeChangeListener {
    private lateinit var binding: ActivityMainBoardBinding
    private var isHandPressed: Boolean = true
    private var isPenMode: Boolean = false
    private var isShapeMode: Boolean = false
    private var selectedImageView: ImageView? = null
    private val jumpDistance = -30f

    private val pencilMinSize = 1f
    private val pencilMaxSize = 15f
    private val highlighterMinSize = 40f
    private val highlighterMaxSize = 70f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBoardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.canvasView.setOnModeChangeListener(this)

        binding.ivPenButton.setOnClickListener {
            if (!isPenMode) {
                binding.cvPen.visibility = View.VISIBLE
                binding.cvShape.visibility = View.GONE
                isPenMode = true
                isShapeMode = false
                binding.ivPenButton.setImageResource(R.drawable.pen_pressed)
                binding.ivShapeButton.setImageResource(R.drawable.shape_normal)
            } else {
                binding.cvPen.visibility = View.GONE
                isPenMode = false
                binding.ivPenButton.setImageResource(R.drawable.pen_normal)
            }
        }

        binding.ivShapeButton.setOnClickListener {
            if (!isShapeMode) {
                binding.cvShape.visibility = View.VISIBLE
                binding.cvPen.visibility = View.GONE
                isShapeMode = true
                isPenMode = false
                binding.ivPenButton.setImageResource(R.drawable.pen_normal)
                binding.ivShapeButton.setImageResource(R.drawable.shape_pressed)
            } else {
                binding.cvShape.visibility = View.GONE
                isShapeMode = false
                binding.ivPenButton.setImageResource(R.drawable.pen_normal)
            }
        }


        binding.handButton.setOnClickListener {
            if (!isHandPressed) {
                Log.d("hand", "onCreate: 1")
                binding.canvasView.setMoveMode(false)
                isHandPressed = !isHandPressed
            } else {
                Log.d("hand", "onCreate: 2")
                binding.canvasView.setMoveMode(true)
                isHandPressed = !isHandPressed
            }

        }

        binding.ivClearButton.setOnClickListener {
            binding.canvasView.clearCanvas()
        }

        binding.brushSizeSeekBar.setOnSeekBarChangeListener(object :
            SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val size = if (binding.canvasView.isPencilMode()) {
                    // 计算铅笔大小
                    pencilMinSize + (progress / 100f) * (pencilMaxSize - pencilMinSize)
                } else {
                    // 计算荧光笔大小
                    highlighterMinSize + (progress / 100f) * (highlighterMaxSize - highlighterMinSize)
                }
                // 更新画笔大小
                binding.canvasView.setBrushSize(size)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                // 不需要实现
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                // 不需要实现
            }
        })

        binding.ivBoardBack.setOnClickListener {
            finish()
        }

        val images = listOf(
            binding.ivRectangle,
            binding.ivTriangle,
            binding.ivCircle,
            binding.pencilButton,
            binding.highlighterButton,
            binding.eraserButton,
            binding.ivTextBox
        )

        images.forEach { imageView ->
            imageView.setOnClickListener {
                handleImageClick(imageView)
                handleAction(imageView)
            }
        }


    }

    private fun handleAction(imageView: ImageView) {
        when (imageView) {
            binding.ivRectangle -> {
                binding.canvasView.setShapeMode(Shape.RECTANGLE)
                binding.canvasView.setMoveMode(false)
            }

            binding.ivTriangle -> {
                binding.canvasView.setShapeMode(Shape.TRIANGLE)
                binding.canvasView.setMoveMode(false)
            }

            binding.ivCircle -> {
                binding.canvasView.setShapeMode(Shape.CIRCLE)
                binding.canvasView.setMoveMode(false)
            }

            binding.pencilButton -> {
                binding.canvasView.setPaintMode(true)
                binding.canvasView.setMoveMode(false)
            }

            binding.highlighterButton -> {
                binding.canvasView.setPaintMode(false)
                binding.canvasView.setMoveMode(false)
            }

            binding.eraserButton -> {
                binding.canvasView.setEraserMode(true)
            }

            binding.ivTextBox -> {
                binding.canvasView.setTextBoxMode(true)
                binding.canvasView.setMoveMode(false)
            }

        }
    }

    private fun handleImageClick(imageView: ImageView) {
        if (selectedImageView != null && selectedImageView == imageView) {
            // 如果点击的是当前已经跳起的图片，则保持跳起状态
            return
        }

        // 如果有其他图片已经跳起，恢复其原始状态
        selectedImageView?.let {
            ObjectAnimator.ofFloat(it, "translationY", 0f).start()
        }

        // 设置当前点击的图片跳起
        ObjectAnimator.ofFloat(imageView, "translationY", jumpDistance).start()

        // 更新当前选中的图片
        selectedImageView = imageView
    }

    override fun onMoveModeChanged(isMoveMode: Boolean) {
        // 在这里处理模式变化
        // 例如：更新UI、显示提示等
        if (isMoveMode) {
            binding.handButton.setImageResource(R.drawable.raisehand_pressed)
            Log.d("hhh", "onMoveModeChanged: $isMoveMode")

        } else {
            binding.handButton.setImageResource(R.drawable.raisehand_normal)
            Log.d("hhh", "onMoveModeChanged: $isMoveMode")
        }
    }
}