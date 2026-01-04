package top.allone.app.rfid_demo.utils.baseutils;


import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import top.allone.app.rfid_demo.R;
import top.allone.app.mylibrary.util.ActUtil;


public class DialogUtils {
    private IosDialog iosDialog = null;
    private static DialogUtils dialogUtils;
    String TAG = "DialogUtil";

    private DialogUtils() {

    }


    public static DialogUtils getInstant() {
        if (dialogUtils == null) {
            dialogUtils = new DialogUtils();
        }
        return dialogUtils;
    }

    public Boolean isShowing() {
        if (iosDialog != null) {
            return iosDialog.isShowing();
        } else {
            return false;
        }
    }

    //关闭dialog
    public void hideTcIosDialog() {
        if (isShowing()) {
            iosDialog.dismiss();
        }
    }

    public void showTcIosDialog() {
//        ActivityUtil.getInstant().closeAllActivityExceptLogin();
//        Activity activity = MyApplication.getInstance().getLifecycleCallbacks().getResumeActivity();
        Activity activity = ActUtil.getInstance().getTopActivity();
        if (activity == null) {
            return;
        }
        if (activity.isFinishing()) {
            activity = ActUtil.getInstance().getTopActivity();
        }
        if (activity == null) {
            return;
        }
        Activity finalActivity = activity;
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (iosDialog != null) {
                    if (!iosDialog.isShowing() && !finalActivity.isFinishing()) {
                        iosDialog.show();
                    }
                } else {
                    Log.e(TAG, "测试finfish: " + finalActivity.isFinishing());
                    if (!finalActivity.isFinishing()) {
                        iosDialog = new IosDialog(finalActivity, false, "登录信息失效");
                        iosDialog.setLeftGone(true);
                        iosDialog.setOnCenterItemClickListener(new IosDialog.OnCenterItemClickListener() {
                            @Override
                            public void onCenterItemClick(IosDialog dialog, View view) {
                                //被T退出登录

                                ActUtil.getInstance().killAllActivity();
                                dialog.dismiss();
                                iosDialog = null;
                            }
                        });
                        iosDialog.show();
                    }
                }


            }
        });
    }


    public Dialog getLoadDialog(Context context, String progressMsg, boolean canCancel) {
        Dialog dialog_loading = new Dialog(context);
//        dialog_loading.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog_loading.setCancelable(canCancel);

        View sv = LayoutInflater.from(context).inflate(R.layout.dialog_progress, null, false);
        if (!TextUtils.isEmpty(progressMsg)) {
            ((TextView) sv.findViewById(R.id.txtTips)).setText(progressMsg);
        }

        if ((dialog_loading != null) && (!dialog_loading.isShowing())) {
//            dialog_loading.getWindow().setBackgroundDrawable(new ColorDrawable(0));
            dialog_loading.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog_loading.getWindow().setDimAmount(0f);
            dialog_loading.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            dialog_loading.getWindow().setContentView(sv);
            //透明0.5S，保证接口快速返回的时候，用户看不见弹窗，当接口返回超过0.5S后显示
            dialog_loading.getWindow().setWindowAnimations(R.style.DialogAnimTra);
            if (!dialog_loading.isShowing()) {
                dialog_loading.show();
            }
        }
        return dialog_loading;
    }
}
