package top.allone.app.rfid_demo.utils;

import android.content.Context;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;

/**
 * 简单音频播放工具类
 */
public class SimpleAudioUtil {

    private static MediaPlayer mediaPlayer;
    private static Handler handler = new Handler(Looper.getMainLooper());
    private static Runnable stopRunnable;

    /**
     * 播放报警音频（简单方式）
     *
     * @param context 上下文
     */
    public static void playBaoJing(Context context) {
        try {
            // 先释放之前的资源
            release();

            // 创建新的MediaPlayer实例
            int resId = context.getResources().getIdentifier("baojing", "raw", context.getPackageName());
            if (resId != 0) {
                mediaPlayer = MediaPlayer.create(context, resId);
                if (mediaPlayer != null) {
                    mediaPlayer.setOnCompletionListener(mp -> {
                        // 循环播放
                        if (mediaPlayer != null) {
                            mediaPlayer.start();
                        }
                    });
                    mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                        release();
                        return true;
                    });
                    mediaPlayer.start();
                }
            } else {
                // 如果找不到资源文件，打印错误日志
                android.util.Log.e("SimpleAudioUtil", "找不到baojing音频资源文件");
            }
        } catch (Exception e) {
            e.printStackTrace();
            release();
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
        stopRunnable = () -> release();
        handler.postDelayed(stopRunnable, 10000); // 10秒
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
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                mediaPlayer = null;
            }
        }
    }
}