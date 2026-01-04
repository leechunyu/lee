package top.allone.app.rfid_demo.utils.baseutils;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.snackbar.Snackbar.SnackbarLayout;
import com.google.android.material.snackbar.SnackbarContentLayout;


import top.allone.app.rfid_demo.MyApplication;
import top.allone.app.rfid_demo.R;
import top.allone.app.mylibrary.util.ActUtil;

public class ToastUtils {
    private static Toast toast = null;
    private static Toast toastBottom = null;

    public static void showToastBottom(Context context, String text) {
        if (context == null) {
            return;
        }
        if (toastBottom == null) {
            toastBottom = Toast.makeText(context, text, Toast.LENGTH_SHORT);
        } else {
            toastBottom.setText(text);
            toastBottom.setDuration(Toast.LENGTH_SHORT);
        }

        toastBottom.setGravity(Gravity.BOTTOM, 0, 0);
        if (Looper.myLooper() == Looper.getMainLooper()) {
            //判断当前是否是UI线程
            toastBottom.show();
        }
    }

    public static void showToast(Context context, String text) {
        if (context == null) {
            return;
        }
        if (toast == null) {
            toast = Toast.makeText(context, text, Toast.LENGTH_SHORT);
        } else {
            toast.setText(text);
            toast.setDuration(Toast.LENGTH_SHORT);
        }

        toast.setGravity(Gravity.CENTER, 0, 0);
        if (Looper.myLooper() == Looper.getMainLooper()) {
            //判断当前是否是UI线程
            toast.show();
        }
    }
//
//    public static void showToast(Context context, int textRes) {
//        showToast(context, context.getString(textRes));
//
//    }

    public static void showToast(String str) {
        if (ActUtil.getInstance().getTopActivity() == null || ActUtil.getInstance().getTopActivity().getWindow() == null) {
            return;
        }
        showToast(ActUtil.getInstance().getTopActivity().getWindow().getDecorView().getRootView(), str, null);
    }

    public static void showToast(String str, Snackbar.Callback callback) {
        if (ActUtil.getInstance().getTopActivity() == null || ActUtil.getInstance().getTopActivity().getWindow() == null) {
            return;
        }
        showToast(ActUtil.getInstance().getTopActivity().getWindow().getDecorView().getRootView(), str, callback);
    }

    public static void showToast(View view, String str) {
        showToast(view, str, null);
    }

    public static void showToast(View view, String str, Snackbar.Callback callback) {
        showToast(view, str, callback, Gravity.CENTER);
    }

    @SuppressLint("RestrictedApi")
    public static void showToast(View view, String str, Snackbar.Callback callback, int gravity) {
        Snackbar snackbar = Snackbar.make(view, str, Snackbar.LENGTH_SHORT).setAnimationMode(Snackbar.ANIMATION_MODE_FADE);
//        snackbar.setBackgroundTint(Color.parseColor("#CC000000"));
        snackbar.setTextColor(Color.WHITE);
        snackbar.setText(str);

        snackbar.getView();
        SnackbarLayout snackbarLayout = (SnackbarLayout) snackbar.getView();
        //设置布局居中
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.gravity = gravity;
        snackbarLayout.setBackgroundColor(Color.TRANSPARENT);
        snackbarLayout.setLayoutParams(params);

        SnackbarContentLayout snackbarView = (SnackbarContentLayout) snackbarLayout.getChildAt(0);
        if (MyApplication.context != null) {
            snackbarView.setBackground(MyApplication.context.getDrawable(R.drawable.bg_4_radius_black_cc));
        }
        snackbarView.setPadding(0, 0,
                0,
                0);
        FrameLayout.LayoutParams params2 = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params2.setMargins(0, 0, 0, 0);
        snackbarView.setLayoutParams(params2);

        if (snackbarView.getChildAt(0) instanceof TextView) {
            TextView textView = (TextView) snackbarView.getChildAt(0);
            textView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
            textView.setPadding(CommoUtil.dip2px(MyApplication.context, 16), 0, CommoUtil.dip2px(MyApplication.context, 16), 0);
        }
        snackbar.addCallback(callback);
        snackbar.show();
    }
}
