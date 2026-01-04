package top.allone.app.rfid_demo.base;


import android.content.Intent;
import android.os.Bundle;


public interface IBaseFragment {

    int setLayoutresourceid();

    void initView();


    void init();

    void loge(String log);

    void showLoading(int strRec);

    void showLoading(String progressMsg, boolean canCancel);

    void showLoading(int strRec, boolean canCancel);

    void hideLoading();

    void showMsg(String Msg);

    void openActivity(Class<?> pClass);

    void openActivity(Class<?> pClass, Bundle pBundle);

    void openIntentActivity(Class<?> pClass, Intent intent);

    void setBarDark(boolean isDark);


    void baseError(String msg, int sequent, int type);

    void baseError(String msg, int sequent);
}
