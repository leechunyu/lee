package top.allone.app.rfid_demo.utils;

import android.content.Context;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;

/**
 * 音频播放工具类
 */
public class AudioUtil {

    private static MediaPlayer mediaPlayer;
    private static Handler handler = new Handler(Looper.getMainLooper());
    private static Runnable stopRunnable;

    /**
     * 播放报警音频
     *
     * @param context 上下文
     */
    public static void playBaoJing(Context context) {
        stopBaoJing(); // 停止当前播放

        mediaPlayer = MediaPlayer.create(context, context.getResources().getIdentifier("baojing", "raw", context.getPackageName()));
        if (mediaPlayer != null) {
            mediaPlayer.setOnCompletionListener(mp -> {
                // 循环播放
                if (mediaPlayer != null) {
                    mediaPlayer.start();
                }
            });

            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                // 出现错误时释放资源
                release();
                return true;
            });

            mediaPlayer.start();
        }
    }

    /**
     * 播放报警音频，10秒后自动停止
     *
     * @param context 上下文
     */
    public static void playBaoJingWithTimeout(Context context) {
        playBaoJing(context);

        // 移除之前可能存在的回调
        if (stopRunnable != null) {
            handler.removeCallbacks(stopRunnable);
        }

        // 10秒后停止播放
        stopRunnable = () -> stopBaoJing();
        handler.postDelayed(stopRunnable, 10000); // 10秒
    }

    /**
     * 停止播放报警音频
     */
    public static void stopBaoJing() {
        // 移除回调
        if (stopRunnable != null) {
            handler.removeCallbacks(stopRunnable);
            stopRunnable = null;
        }

        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 暂停播放报警音频
     */
    public static void pauseBaoJing() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
    }

    /**
     * 继续播放报警音频
     */
    public static void resumeBaoJing() {
        if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
            mediaPlayer.start();
        }
    }

    /**
     * 释放资源
     */
    public static void release() {
        // 移除回调
        if (stopRunnable != null) {
            handler.removeCallbacks(stopRunnable);
            stopRunnable = null;
        }

        if (mediaPlayer != null) {
            try {
                mediaPlayer.release();
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                mediaPlayer = null;
            }
        }
    }

    /**
     * 判断是否正在播放报警音频
     *
     * @return true表示正在播放
     */
    public static boolean isPlaying() {
        return mediaPlayer != null && mediaPlayer.isPlaying();
    }
}