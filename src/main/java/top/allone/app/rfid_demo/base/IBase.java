package top.allone.app.rfid_demo.base;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;


public interface IBase {
    void showLoading(int strRec);

    void showLoading(String progressMsg, boolean canCancel);

    void showLoading(int strRec, boolean canCancel);

    void hideLoading();

    void showMsg(String Msg);

    void showMsgCenter(String Msg);

    void openActivity(Class<?> pClass);

    void openActivityAndRResult(Class<?> pClass, int requestCode);

    void openActivityIntentAndRResult(Intent intent, int requestCode);

    void openActivity(Class<?> pClass, Bundle pBundle);

    void openIntentActivity(Intent intent);

    void openActivityAndClose(Class<?> pClass);

    void openActivityAndClose(Class<?> pClass, Bundle pBundle);

    void finishThis();

    void loge(String log);

    int setLayoutresourceid();

    void init();

    void initData();

    void initListener();

    void setBarDark(boolean isDark);

    void titleBarMarginTop(View view);


    void baseError(String msg, int sequent, int type);

    void baseError(String msg, int sequent);
}
