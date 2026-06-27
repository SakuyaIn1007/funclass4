package com.example.thelesson.fragment

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.thelesson.adapter.ViewPagerAdapter
import com.example.thelesson.databinding.FragmentTvBinding
import com.example.thelesson.defItems.WebSocketClient
import com.google.android.exoplayer2.DefaultRenderersFactory
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.ui.PlayerView
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class LiveFragment: Fragment() {
    private var _binding: FragmentTvBinding? = null
    private val binding get() = _binding!!
    private lateinit var playerView:PlayerView
    private var player: ExoPlayer? = null
    private val retryDelayMillis = 500L
    private lateinit var webSocketClient:WebSocketClient
    private var classId=-1
    private var realName:String?=null


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding=FragmentTvBinding.inflate(inflater,container,false)

        val sharedPreferences = requireActivity().getSharedPreferences("TeacherPrefs", Context.MODE_PRIVATE)
        classId = sharedPreferences.getInt("ClassId",-1)

        val classroomPreferences = requireActivity().getSharedPreferences("classroom_prefs", Context.MODE_PRIVATE)
        realName = classroomPreferences.getString("realName", null) // 初始化 realName
        Log.d("sdh", "RealName in onCreate: $realName")

        var wsUrl = "ws://47.121.185.247:8888/websocket/classroom/$classId"
//        binding.rtmpUrl.text=wsUrl
        webSocketClient = WebSocketClient(wsUrl)
        // 在这里配置控件
        setupPlayerView()
        initializePlayer()
        setupTabLayoutWithViewPager()
        return binding.root
    }
    private fun setupPlayerView() {
        // 设置 PlayerView (iv_PPT)
       playerView = binding.ivPPT
        // 可以在这里配置播放器的相关内容，例如播放器实例
    }

    private fun setupTabLayoutWithViewPager() {
        // 设置 TabLayout 和 ViewPager2 的联动
        val tabLayout = binding.tablayout
        val viewPager = binding.viewPager

        // 为 ViewPager 设置适配器
        viewPager.adapter = ViewPagerAdapter(requireActivity())

        // 绑定 TabLayout 和 ViewPager2
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "聊天"
                1 -> "成员"
                else -> null
            }
        }.attach()
    }
    private fun initializePlayer() {
        val renderersFactory = DefaultRenderersFactory(requireContext()).apply {
            setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER)
        }

        player = ExoPlayer.Builder(requireContext(), renderersFactory).build().also { exoPlayer ->
            playerView.player = exoPlayer

            // 设置视频路径
            val videoPath = "rtmp://8.130.33.78:1935/compressed_stream/$classId"

            val mediaItem = MediaItem.fromUri(Uri.parse(videoPath))

            // 准备播放器
            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.prepare()
            exoPlayer.play()

            // 添加监听器
            exoPlayer.addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    handlePlayerError(error)
                }
            })
        }
    }

    private fun handlePlayerError(error: PlaybackException) {
        // 显示错误信息
        // 这里可以根据需要显示Toast或Log

        // 延迟一段时间后重新初始化播放器
        GlobalScope.launch(Dispatchers.Main) {
            delay(retryDelayMillis)
            player?.release()  // 释放当前播放器
            initializePlayer()  // 重新初始化播放器
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        webSocketClient.close()
    }

}