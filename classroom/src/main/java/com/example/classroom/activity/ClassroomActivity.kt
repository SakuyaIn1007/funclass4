package com.example.classroom.activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.PointF
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.classroom.comment.CommentAdapter
import com.example.classroom.databinding.ActivityClassroomBinding
import com.example.classroom.floatingball.stuFloatingBall
import com.example.classroom.popupwindow.CustomPopupWindow
import com.example.classroom.viewmodel.ClassroomViewModel
import com.example.classroom.viewmodel.ClassEndEvent
import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.core.content.res.ResourcesCompat
import com.example.classroom.R
import com.google.android.exoplayer2.DefaultRenderersFactory
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.ui.PlayerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import lib.homhomlib.view2.DivergeView
import android.app.AlertDialog
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.interactiveboard.MainBoard
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import android.Manifest
import android.os.Environment
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.bookresources.BookResourcesActivity
import com.example.gamemodule.GameModuleActivity
import com.example.interactivevideo.InteractiveVideoActivity
import org.jxxy.debug.notebook.NotebookActivity

class ClassroomActivity : BaseActivity() , CustomPopupWindow.OnRaiseHandClickListener,CustomPopupWindow.OnMarkClickListener ,CustomPopupWindow.OnExitClickListener,CustomPopupWindow.OnBoardClickListener,CustomPopupWindow.OnBookClickListener,CustomPopupWindow.OnNoteClickListener{

    private lateinit var binding: ActivityClassroomBinding
    private lateinit var adapter: CommentAdapter
    private lateinit var customPopupWindow: CustomPopupWindow
    private lateinit var viewModel: ClassroomViewModel
    private val SYSTEM_ALERT_WINDOW_PERMISSION_CODE = 1234
    private val REQUEST_WRITE_STORAGE = 112
    private lateinit var stuFloatingBall: stuFloatingBall
    private var realName: String? = null

    private lateinit var mDivergeView: DivergeView
    private lateinit var LikeButton: ImageView
    private var LikeList: ArrayList<Bitmap> = ArrayList()
    private var mIndex = 0


    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView
    private val retryDelayMillis = 500L

    private var classId=0
    private var className:String?=null
    private var userId=0

    private lateinit var ivScreenshots: ImageView
    private lateinit var mCardView: CardView

    private val mHandler = Handler(Looper.getMainLooper())
    private lateinit var animation: Animation
    private val CAPTURE_SHOW_TIMEOUT = 800L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityClassroomBinding.inflate(layoutInflater)
        setContentView(binding.root)

        playerView = binding.ivPPT

        binding.btHudong.setOnClickListener {
            val intent=Intent(this, InteractiveVideoActivity::class.java)
            startActivity(intent)
        }
        binding.btYouxi.setOnClickListener {
            val intent=Intent(this, GameModuleActivity::class.java)
            startActivity(intent)
        }


        // 检查和请求权限
        val overlayFragment=YuxiCardActivity()
        checkPermissions()
        supportFragmentManager.beginTransaction()
            .add(android.R.id.content, overlayFragment)
            .addToBackStack(null)
            .commit()


        //结果信息   className  realName  isCheckIn  QuizCount  QuizRightCount  ActivityLevel
        className=intent.getStringExtra("className")
        userId=intent.getIntExtra("userId",0)



        classId = intent.getIntExtra("classId", -1)
        Log.d("sdh", "onCreate: $classId")

        val classroomPreferences = getSharedPreferences("classroom_prefs", Context.MODE_PRIVATE)
        realName = classroomPreferences.getString("realName", null)
        Log.d("sdh", "RealName in onCreate: $realName")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            startActivityForResult(intent, SYSTEM_ALERT_WINDOW_PERMISSION_CODE)
        }

        binding.rvCommentSpace.layoutManager = LinearLayoutManager(this)

        adapter = CommentAdapter(mutableListOf())
        binding.rvCommentSpace.adapter = adapter


        customPopupWindow = CustomPopupWindow(this, binding.ivPPT)
        customPopupWindow.onRaiseHandClickListener = this
        customPopupWindow.onMarkClickListener=this
        customPopupWindow.onExitClickListener=this
        customPopupWindow.onBoardClickListener=this
        customPopupWindow.onBookClickListener=this
        customPopupWindow.onNoteClickListener=this


        binding.ivPPT.setOnClickListener {
            if (customPopupWindow?.isShowing() == true) {
                customPopupWindow?.dismiss()
            } else {
                customPopupWindow?.show()
            }
        }



        val parentLayout = binding.ivPPT.parent as ConstraintLayout
        stuFloatingBall = stuFloatingBall(this)
        stuFloatingBall.attachToParent(binding.ivPPT)
        val layoutParams = ConstraintLayout.LayoutParams(
            ConstraintLayout.LayoutParams.WRAP_CONTENT,
            ConstraintLayout.LayoutParams.WRAP_CONTENT
        )
        parentLayout.addView(stuFloatingBall, layoutParams)

        // 初始化 ViewModel
        viewModel = ViewModelProvider(this)[ClassroomViewModel::class.java]
        viewModel.initialize(classId, userId, realName)

        // 观察 ViewModel 数据变化
        observeViewModel()

        initializePlayer()

        binding.ivSend2.setOnClickListener {
            viewModel.incrementActivityLevel()
            val commentText = binding.edInputField.text.toString()
            if (commentText.isNotBlank()) {
                viewModel.sendComment(realName, commentText)
                binding.edInputField.text.clear()
            }
        }


        LikeButton = findViewById(R.id.iv_Like)

        LikeList.add((ResourcesCompat.getDrawable(resources, R.drawable.ic_praise_sm1, null) as BitmapDrawable).bitmap)
        LikeList.add((ResourcesCompat.getDrawable(resources, R.drawable.ic_praise_sm2, null) as BitmapDrawable).bitmap)
        LikeList.add((ResourcesCompat.getDrawable(resources, R.drawable.ic_praise_sm3, null) as BitmapDrawable).bitmap)
        LikeList.add((ResourcesCompat.getDrawable(resources, R.drawable.ic_praise_sm4, null) as BitmapDrawable).bitmap)
        LikeList.add((ResourcesCompat.getDrawable(resources, R.drawable.ic_praise_sm5, null) as BitmapDrawable).bitmap)
        LikeList.add((ResourcesCompat.getDrawable(resources, R.drawable.ic_praise_sm6, null) as BitmapDrawable).bitmap)

        LikeButton.setOnClickListener {
            viewModel.incrementActivityLevel()
            viewModel.sendLike(realName)
            if (mIndex == 5) {
                mIndex = 0
            }
            mDivergeView.startDiverges(mIndex)
            mIndex++
        }

        mDivergeView = findViewById(R.id.divergeView)
        mDivergeView.post {
            mDivergeView.setEndPoint(PointF(mDivergeView.measuredWidth / 2f, 0f))
            mDivergeView.setDivergeViewProvider(Provider())
        }


        //标记截图和动画实现
        ivScreenshots = findViewById(R.id.iv_capture)
        mCardView = findViewById(R.id.cardView)

        animation = AnimationUtils.loadAnimation(this, R.anim.scale_animation)
        animation.fillAfter = true

        animation.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation) {}
            override fun onAnimationEnd(animation: Animation) {
                mHandler.postDelayed(captureViewRunnable, CAPTURE_SHOW_TIMEOUT)
            }
            override fun onAnimationRepeat(animation: Animation) {}
        })


    }

    private fun observeViewModel() {
        viewModel.comments.observe(this) { commentsList ->
            adapter = CommentAdapter(commentsList)
            binding.rvCommentSpace.adapter = adapter
            if (commentsList.isNotEmpty()) {
                binding.rvCommentSpace.scrollToPosition(commentsList.size - 1)
            }
        }

        viewModel.signInEvent.observe(this) { event ->
            if (event != null) {
                CheckInUUID = event.uuid
                showSignInDialog(event.teacherName, event.signInText)
                stuFloatingBall.setCheckInContent(event.teacherName, event.signInText)
                viewModel.resetSignInEvent()
            }
        }

        viewModel.quizEvent.observe(this) { event ->
            if (event != null) {
                viewModel.MultipleUUID = event.uuid
                viewModel.MultipleAnswer = event.answer
                stuFloatingBall.setQuizContent("课堂习题", event.question)
                stuFloatingBall.setMultipleChoice(event.options)
                showQuizDiaglog(event.teacherName)
                viewModel.resetQuizEvent()
            }
        }

        viewModel.classEndEvent.observe(this) { event ->
            if (event != null) {
                navigateToClassResult(event)
                viewModel.resetClassEndEvent()
            }
        }
    }

    private var CheckInUUID: String? = null

    override fun onPause() {
        super.onPause()
        mHandler.removeCallbacks(captureViewRunnable)
    }

    private val captureViewRunnable = Runnable {
        mCardView.clearAnimation()
        mCardView.visibility = View.INVISIBLE
    }

    private fun checkPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), REQUEST_WRITE_STORAGE)
        }
    }


    /**
     * 截取 playerView 的显示区域
     */
    private fun screenCapture(view: View) {
        try {
            if (view.visibility != View.VISIBLE) {
                Log.e("screenCapture", "View is not visible")
                return
            }

            val location = IntArray(2)
            view.getLocationOnScreen(location)
            val x = location[0]
            val y = location[1]
            val width = view.width
            val height = view.height

            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.translate(-x.toFloat(), -y.toFloat())
            view.rootView.draw(canvas)

            val now = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "Screenshot_$now.png"
            val directory = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            val file = File(directory, fileName)
            try {
                val outputStream = FileOutputStream(file)
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                outputStream.flush()
                outputStream.close()
                viewModel.addScreenshotPath(file.absolutePath)
                Toast.makeText(this, "截图已保存", Toast.LENGTH_SHORT).show()
            } catch (e: IOException) {
                e.printStackTrace()
                Toast.makeText(this, "无法保存截图", Toast.LENGTH_SHORT).show()
            }

            viewModel.uploadBitmap(file, userId)

            updateImageCapture(bitmap)
        } catch (e: Exception) {
            Log.e("screenCapture", "Error capturing screen: ${e.message}", e)
        }
    }


    private fun updateImageCapture(screenBitmap: Bitmap) {
        runOnUiThread {
            mCardView.visibility = View.VISIBLE
            ivScreenshots.setImageBitmap(screenBitmap)
        }
        mCardView.startAnimation(animation)
    }




    inner class Provider : DivergeView.DivergeViewProvider {
        override fun getBitmap(obj: Any): Bitmap {
            return LikeList[obj as Int]
        }
    }

    //处理 iv_Exit 按钮点击事件
    override fun onExitClicked() {
        navigateToClassResult()
        finish()
    }

    private fun navigateToClassResult(event: ClassEndEvent? = null) {
        val intent = Intent(this, New_ClassResultActivity::class.java)
        if (event != null) {
            intent.putExtra("classname", event.className)
            intent.putExtra("realname", event.realName)
            intent.putExtra("ischeckin", event.isCheckIn)
            intent.putExtra("quizcount", event.quizCount)
            intent.putExtra("quizroghtcount", event.quizRightCount)
            intent.putExtra("activitylevel", event.activityLevel)
            intent.putStringArrayListExtra("screenshot_list", ArrayList(event.screenshotList))
        } else {
            intent.putExtra("classname", className)
            intent.putExtra("realname", realName)
            intent.putExtra("ischeckin", viewModel.isCheckIn.value ?: false)
            intent.putExtra("quizcount", viewModel.quizCount.value ?: 0)
            intent.putExtra("quizroghtcount", viewModel.quizRightCount.value ?: 0)
            intent.putExtra("activitylevel", viewModel.activityLevel.value ?: 0)
            intent.putStringArrayListExtra("screenshot_list", ArrayList(viewModel.screenshotList))
        }
        startActivity(intent)
    }

    // 处理 iv_Mark 按钮点击事件
    override fun onMarkClicked() {
        viewModel.incrementActivityLevel()
        Log.d("mark", "onMarkClicked: 111111")
        screenCapture(playerView)

        Log.d("mark", "onMarkClicked: 222222")
    }


    override fun onBookClicked() {
        val intent = Intent(this, BookResourcesActivity::class.java)
        startActivity(intent)
    }

    override fun onNoteClicked() {
        val intent=Intent(this, NotebookActivity::class.java)
        startActivity(intent)
    }

    override fun onRaiseHandClicked() {
        viewModel.incrementActivityLevel()
        viewModel.sendRaiseHand(realName)
    }

    override fun onBoardClicked(){
        viewModel.incrementActivityLevel()
        Log.d("dadadada", "onBoardClicked: ")
        val intent = Intent(this, MainBoard::class.java)
        startActivity(intent)

    }

    fun onAgree(){
        val builder = AlertDialog.Builder(this)
        builder.setTitle("投票")
        builder.setMessage("投票成功！！!")
        builder.setPositiveButton("确定") { dialog, _ ->
            dialog.dismiss()
        }
        builder.create().show()
    }


    //签到iv_submitCheckIn按钮的点击事件，用WebSocket传给老师端
    fun onCheckInSubmit() {
        viewModel.incrementActivityLevel()
        Toast.makeText(this, "Check-in Submitted", Toast.LENGTH_SHORT).show()
        viewModel.sendCheckIn(realName, CheckInUUID)

        val builder = AlertDialog.Builder(this)
        builder.setTitle("签到结果")
        builder.setMessage("签到成功！！！")
        builder.setPositiveButton("确定") { dialog, _ ->
            dialog.dismiss()
        }
        builder.create().show()

    }

    //学生点击iv_submit提交单选题答案，用WebSocket传给老师端
    fun submitQuizAnswer(selectedAnswer:String?){
        viewModel.incrementActivityLevel()
        Toast.makeText(this, "submitQuizAnswer  $selectedAnswer", Toast.LENGTH_SHORT).show()
        viewModel.sendQuizAnswer(realName, selectedAnswer, viewModel.MultipleUUID)

        val builder = AlertDialog.Builder(this)

        if (viewModel.MultipleAnswer == selectedAnswer) {
            builder.setTitle("回答结果")
            builder.setMessage("恭喜！回答正确！！！")
            viewModel.incrementQuizRightCount()
        } else {
            builder.setTitle("回答结果")
            builder.setMessage("回答错误。正确答案为 ${viewModel.MultipleAnswer}")
        }
        builder.setPositiveButton("确定") { dialog, _ ->
            dialog.dismiss()
        }
        builder.create().show()
    }


    private fun showSignInDialog(teacherName: String, signInText: String) {
        AlertDialog.Builder(this).apply {
            setTitle("签到提醒")
            setMessage("$teacherName 发起了签到!!!")
            setPositiveButton("确定") { dialog, _ ->
                dialog.dismiss()
            }
            setCancelable(false)
            show()
        }
    }

    private fun showQuizDiaglog(teacherName: String){
        AlertDialog.Builder(this).apply {
            setTitle("课堂习题")
            setMessage("$teacherName 发来了一道课堂习题！！！")
            setPositiveButton("确定"){ dialog,_ ->
                dialog.dismiss()

            }
            setCancelable(false)
            show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == SYSTEM_ALERT_WINDOW_PERMISSION_CODE) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "需要 SYSTEM_ALERT_WINDOW 权限来显示悬浮窗", Toast.LENGTH_SHORT).show()
            }
        }
    }


    private fun initializePlayer() {
        val renderersFactory = DefaultRenderersFactory(this).apply {
            setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER)
        }

        player = ExoPlayer.Builder(this, renderersFactory).build().also { exoPlayer ->
            playerView.player = exoPlayer

            val videoPath = "rtmp://8.130.33.78:1935/compressed_stream/$classId"
            val mediaItem = MediaItem.fromUri(Uri.parse(videoPath))

            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.prepare()
            exoPlayer.play()

            exoPlayer.addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    handlePlayerError(error)
                }
            })
        }
    }

    private fun handlePlayerError(error: PlaybackException) {
        GlobalScope.launch(Dispatchers.Main) {
            delay(retryDelayMillis)
            player?.release()
            initializePlayer()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        LikeList.clear()
    }
}
