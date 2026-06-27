package com.example.interactivevideo;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.interactivevideo.databinding.VideoshowLayoutBinding;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ChenRanActivity extends BaseActivity {
    private VideoshowLayoutBinding binding;
    private List<String> videoListA = new ArrayList<>();
    private List<String> videoListB = new ArrayList<>();
    private List<String> videoListC = new ArrayList<>();
    private static final int REQUEST_PERMISSION_CODE = 1;
    private ExoPlayer player;
    private PropertyValuesHolder valuesHolder1;
    private PropertyValuesHolder valuesHolder2;
    private PropertyValuesHolder valuesHolder3;
    //第几次选择
    private Integer countA = 0;
    private Integer countB = 0;
    private Integer countC = 0;
    private Integer count=0;
    private boolean isEnd = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = VideoshowLayoutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Collections.addAll(videoListA, "6-1.mp4");
        Collections.addAll(videoListB, "1-2.mp4", "2-2.mp4", "3-2.mp4", "5-2.mp4", "7-2.mp4");
        Collections.addAll(videoListC, "4-1.mp4", "8-1.mp4");

        clickAnimationInit();

        //手动获取权限
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                    REQUEST_PERMISSION_CODE);
        } else {
            initializePlayer();
        }

        binding.A.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ObjectAnimator objectAnimator
                        = ObjectAnimator.ofPropertyValuesHolder(binding.A, valuesHolder1, valuesHolder2);
                objectAnimator.setDuration(400);
                // 添加动画监听器
                objectAnimator.addListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        // 动画执行完毕后执行的操作
                        String url = videoListA.get(countA++);
                        handleInteraction(url);
                        binding.A.setVisibility(View.INVISIBLE);
                        binding.B.setVisibility(View.INVISIBLE);
                        binding.C.setVisibility(View.INVISIBLE);
                    }
                });
                objectAnimator.start();
            }
        });

        binding.B.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ObjectAnimator objectAnimator
                        = ObjectAnimator.ofPropertyValuesHolder(binding.B, valuesHolder1, valuesHolder2);
                objectAnimator.setDuration(400);
                // 添加动画监听器
                objectAnimator.addListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        // 动画执行完毕后执行的操作
                        String url = videoListB.get(countB++);
                        handleInteraction(url);
                        binding.A.setVisibility(View.INVISIBLE);
                        binding.B.setVisibility(View.INVISIBLE);
                        binding.C.setVisibility(View.INVISIBLE);
                    }
                });
                objectAnimator.start();
            }
        });

        binding.C.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ObjectAnimator objectAnimator
                        = ObjectAnimator.ofPropertyValuesHolder(binding.C, valuesHolder1, valuesHolder2);
                objectAnimator.setDuration(400);
                // 添加动画监听器
                objectAnimator.addListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        // 动画执行完毕后执行的操作
                        String url = videoListC.get(countC++);
                        handleInteraction(url);
                        binding.A.setVisibility(View.INVISIBLE);
                        binding.B.setVisibility(View.INVISIBLE);
                        binding.C.setVisibility(View.INVISIBLE);
                    }
                });
                objectAnimator.start();
            }
        });

        // Set up listener for playback state changes
        player.addListener(new Player.Listener() {
            @Override
            public void onPlaybackStateChanged(int playbackState) {
                if (playbackState == Player.STATE_ENDED) {
                    // Video playback is complete
                    onVideoPlaybackCompleted();
                }
            }
        });

    }

    private void onVideoPlaybackCompleted() {
        // Handle video playback completion
        if ((countA >= videoListA.size()) && (countB >= videoListB.size()) && (countC >= videoListC.size())) {
            finish();
            return;
        }
        if (countB < 3) {
            binding.A.setVisibility(View.VISIBLE);
            binding.B.setVisibility(View.VISIBLE);
            if(count==1){
                binding.A.setText("放弃与刘镕铸合作");
                binding.B.setText("坚持与刘镕铸合作");
            }else if(count==2){
                binding.A.setText("和妹妹在院中聊天");
                binding.B.setText("独自在院中等待");
            }
            count++;
        } else if (countB == 3 && countC == 0) {
            binding.C.setVisibility(View.VISIBLE);
            binding.C.setText("和妹妹在院中聊天");
        } else if (countB < 4) {
            binding.A.setVisibility(View.VISIBLE);
            binding.B.setVisibility(View.VISIBLE);
            binding.A.setText("将蜡纸和竹片藏起来");
            binding.B.setText("将蜡纸和竹片烧毁");
        } else if (countB == 4 && countA == 0) {
            binding.A.setVisibility(View.VISIBLE);
            binding.B.setVisibility(View.VISIBLE);
            binding.A.setText("用《中央日报》包装打掩护");
            binding.B.setText("直接装在黑皮包中");
        } else if (countB < 5) {
            binding.A.setVisibility(View.VISIBLE);
            binding.B.setVisibility(View.VISIBLE);
            binding.A.setText("《挺进报》");
            binding.B.setText("黎明”或者“曙光”");
        }else {
            binding.C.setVisibility(View.VISIBLE);
            binding.C.setText("《挺进报》");
        }
        ObjectAnimator objectAnimatorA = ObjectAnimator.ofPropertyValuesHolder(binding.A, valuesHolder3);
        ObjectAnimator objectAnimatorB = ObjectAnimator.ofPropertyValuesHolder(binding.B, valuesHolder3);
        ObjectAnimator objectAnimatorC = ObjectAnimator.ofPropertyValuesHolder(binding.C, valuesHolder3);
        objectAnimatorA.setDuration(400);
        objectAnimatorB.setDuration(400);
        objectAnimatorC.setDuration(400);
        objectAnimatorA.start();
        objectAnimatorB.start();
        objectAnimatorC.start();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                initializePlayer();
            }
        }
    }
    //初始加载动画
    private void initializePlayer() {
        player = new ExoPlayer.Builder(this).build();
        binding.playerView.setPlayer(player);
        // Use a local file path
        String videoPath = "https://oss-bucket-debug.oss-cn-hangzhou.aliyuncs.com/video/chenran/0.mp4";
        MediaItem mediaItem = MediaItem.fromUri(videoPath);
        player.setMediaItem(mediaItem);
        player.prepare();
        player.play();
    }
    private void handleInteraction(String videoName) {
        // Handle user interaction and load new content
        if (videoName != null) {
            String videoPath = "https://oss-bucket-debug.oss-cn-hangzhou.aliyuncs.com/video/chenran/" + videoName;
            MediaItem mediaItem = MediaItem.fromUri(videoPath);
            player.setMediaItem(mediaItem);
            player.prepare();
            player.play();
        }
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (player != null) {
            player.release();
        }
    }
    private void clickAnimationInit() {
        valuesHolder1 = PropertyValuesHolder.ofFloat("scaleX", 1f, 1.1f, 1f);
        valuesHolder2 = PropertyValuesHolder.ofFloat("scaleY", 1f, 1.1f, 1f);
        valuesHolder3 = PropertyValuesHolder.ofFloat("translationY", 200, 0);
    }
}
