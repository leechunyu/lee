package top.allone.app.rfid_demo.ui.activity;

import android.content.res.AssetFileDescriptor;
import android.media.MediaPlayer;

import java.io.IOException;

public class AudioPlayer {
    private MediaPlayer mediaPlayer;
    private String audioPath;
    private boolean isPrepared = false;
    private OnPlaybackListener playbackListener;

    public interface OnPlaybackListener {
        void onPrepared();

        void onCompletion();

        void onError(String error);

        void onProgress(int currentPosition, int duration);
    }

    public AudioPlayer() {
        initMediaPlayer();
    }

    private void initMediaPlayer() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
        mediaPlayer = new MediaPlayer();
        setupMediaPlayerListeners();
    }

    private void setupMediaPlayerListeners() {
        mediaPlayer.setOnPreparedListener(mp -> {
            isPrepared = true;
            if (playbackListener != null) {
                playbackListener.onPrepared();
            }
        });

        mediaPlayer.setOnCompletionListener(mp -> {
            if (playbackListener != null) {
                playbackListener.onCompletion();
            }
        });

        mediaPlayer.setOnErrorListener((mp, what, extra) -> {
            if (playbackListener != null) {
                playbackListener.onError("播放错误: " + what + ", " + extra);
            }
            return true;
        });
    }

    public void setOnPlaybackListener(OnPlaybackListener listener) {
        this.playbackListener = listener;
    }

    public void setAudioPath(String path) {
        this.audioPath = path;
        isPrepared = false;
    }

    public void prepareAsync() {
        if (audioPath == null || audioPath.isEmpty()) {
            if (playbackListener != null) {
                playbackListener.onError("音频路径为空");
            }
            return;
        }

        try {
            initMediaPlayer();

            mediaPlayer.setDataSource(audioPath);
            mediaPlayer.prepareAsync();
        } catch (IOException e) {
            if (playbackListener != null) {
                playbackListener.onError("准备音频失败: " + e.getMessage());
            }
        }
    }

    public void play() {
        if (mediaPlayer != null && isPrepared) {
            if (!mediaPlayer.isPlaying()) {
                mediaPlayer.start();
            }
        } else if (!isPrepared) {
            prepareAsync();
        }
    }

    public void pause() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
    }

    public void stop() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            isPrepared = false;
        }
    }

    public void replay() {
        if (mediaPlayer != null) {
            mediaPlayer.seekTo(0);
            if (!mediaPlayer.isPlaying()) {
                mediaPlayer.start();
            }
        }
    }

    public void seekTo(int position) {
        if (mediaPlayer != null && isPrepared) {
            mediaPlayer.seekTo(position);
        }
    }

    public int getCurrentPosition() {
        if (mediaPlayer != null && isPrepared) {
            return mediaPlayer.getCurrentPosition();
        }
        return 0;
    }

    public int getDuration() {
        if (mediaPlayer != null && isPrepared) {
            return mediaPlayer.getDuration();
        }
        return 0;
    }

    public boolean isPlaying() {
        return mediaPlayer != null && mediaPlayer.isPlaying();
    }

    public void release() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
            isPrepared = false;
        }
    }
}
