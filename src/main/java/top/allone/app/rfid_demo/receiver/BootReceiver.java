package top.allone.app.rfid_demo.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import top.allone.app.rfid_demo.ui.activity.cw.ControlDActivity;

/**
 * 开机自启动广播接收器
 */
public class BootReceiver extends BroadcastReceiver {
    private static final String TAG = "BootReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            Log.d(TAG, "系统启动完成，启动应用程序");

            // 启动应用的主Activity
            Intent startIntent = new Intent(context, ControlDActivity.class);
            startIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(startIntent);
        }
    }
}