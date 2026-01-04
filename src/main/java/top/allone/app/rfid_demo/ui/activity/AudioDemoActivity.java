package top.allone.app.rfid_demo.ui.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import top.allone.app.rfid_demo.utils.AudioUtil;

public class AudioDemoActivity extends AppCompatActivity {

    private Button btnPlay;
    private Button btnPause;
    private Button btnStop;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(getResources().getIdentifier("activity_audio_rfid_demo", "layout", getPackageName()));

        initViews();
        initListeners();
    }

    private void initViews() {
        int btnPlayId = getResources().getIdentifier("btn_play", "id", getPackageName());
        int btnPauseId = getResources().getIdentifier("btn_pause", "id", getPackageName());
        int btnStopId = getResources().getIdentifier("btn_stop", "id", getPackageName());

        btnPlay = findViewById(btnPlayId);
        btnPause = findViewById(btnPauseId);
        btnStop = findViewById(btnStopId);
    }

    private void initListeners() {
        btnPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (AudioUtil.isPlaying()) {
                    AudioUtil.resumeBaoJing();
                    btnPlay.setText("播放");
                } else {
                    AudioUtil.playBaoJing(AudioDemoActivity.this);
                    btnPlay.setText("重新播放");
                }
            }
        });

        btnPause.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (AudioUtil.isPlaying()) {
                    AudioUtil.pauseBaoJing();
                    btnPlay.setText("继续");
                } else {
                    AudioUtil.resumeBaoJing();
                    btnPlay.setText("播放");
                }
            }
        });

        btnStop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AudioUtil.stopBaoJing();
                btnPlay.setText("播放");
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 释放音频资源
        AudioUtil.release();
    }
}