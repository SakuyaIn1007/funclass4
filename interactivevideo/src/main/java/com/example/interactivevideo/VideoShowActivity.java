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
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.example.interactivevideo.databinding.VideoshowLayoutBinding;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.Player;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class VideoShowActivity extends BaseActivity {
    private String TAG = "---";
    private List<String> videoList = new ArrayList<>();
    private static final int REQUEST_PERMISSION_CODE = 1;
    private ExoPlayer player;
    private VideoshowLayoutBinding binding;
    private PropertyValuesHolder valuesHolder1;
    private PropertyValuesHolder valuesHolder2;
    private PropertyValuesHolder valuesHolder3;
    //第几次选择
    private Integer count = 1;
    private Integer lastChoose;
    private boolean isEnd = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = VideoshowLayoutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Collections.addAll(videoList, "2.mp4", "3.mp4", "4.mp4", "5.mp4");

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
                        handleInteraction(1);
                        lastChoose = 1;
                        binding.A.setVisibility(View.INVISIBLE);
                        binding.B.setVisibility(View.INVISIBLE);
                        binding.C.setVisibility(View.INVISIBLE);
                        count++;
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
                        handleInteraction(2);
                        lastChoose = 2;
                        binding.A.setVisibility(View.INVISIBLE);
                        binding.B.setVisibility(View.INVISIBLE);
                        binding.C.setVisibility(View.INVISIBLE);
                        count++;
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
                        handleInteraction(3);
                        lastChoose = 3;
                        binding.A.setVisibility(View.INVISIBLE);
                        binding.B.setVisibility(View.INVISIBLE);
                        binding.C.setVisibility(View.INVISIBLE);
                        count++;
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
        Log.e(TAG, "onVideoPlaybackCompleted: " + count + " : " + lastChoose);
        // Handle video playback completion
        if (isEnd) {
            finish();
            return;
        }
        if (count != 3 && count < 4) {
            binding.A.setVisibility(View.VISIBLE);
            binding.B.setVisibility(View.VISIBLE);
        }
        if (count > 2) {
            binding.C.setVisibility(View.VISIBLE);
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
        String videoPath = "https://oss-bucket-debug.oss-cn-hangzhou.aliyuncs.com/video/1.mp4";
        MediaItem mediaItem = MediaItem.fromUri(videoPath);
        player.setMediaItem(mediaItem);
        player.prepare();
        player.play();
    }

    private void handleInteraction(Integer choice) {
        // Handle user interaction and load new content
        String videoName = null;
        switch (count) {
            case 1: {
                if (choice == 1) {
                    Toast.makeText(this, "结束", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    videoName = "2.mp4";
                    binding.A.setText("寻求鹰酱的帮助");
                    binding.B.setText("和兔子合作");
                    binding.C.setText("和兔子合作");
                }
                break;
            }
            case 2: {
                if (choice == 1) {
                    videoName = "3.mp4";
                } else {
                    videoName = "4.mp4";
                    binding.C.setText("种花家的崛起");
                }
                break;
            }
            default: {
                if (lastChoose == 1) {
                    videoName = "4.mp4";
                    binding.C.setText("种花家的崛起");
                } else {
                    videoName = "5.mp4";
                    isEnd = true;
                }
                break;
            }
        }

        if (videoName != null) {
            String videoPath = "https://oss-bucket-debug.oss-cn-hangzhou.aliyuncs.com/video/" + videoName;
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

