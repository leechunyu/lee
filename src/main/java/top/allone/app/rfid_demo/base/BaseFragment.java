package top.allone.app.rfid_demo.base;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewbinding.ViewBinding;

import com.bumptech.glide.Glide;
import com.google.android.material.snackbar.Snackbar;
import com.gyf.immersionbar.ImmersionBar;
import com.orhanobut.logger.Logger;

import butterknife.ButterKnife;
import top.allone.app.rfid_demo.R;
import top.allone.app.rfid_demo.ui.customview.TSIosDialog;
import top.allone.app.rfid_demo.utils.LanguageManager;
import top.allone.app.rfid_demo.utils.baseutils.DialogUtils;
import top.allone.app.rfid_demo.utils.baseutils.ToastUtils;


public abstract class BaseFragment<T extends ViewBinding> extends Fragment implements IBaseFragment {


    public T binding;
    public View mContentView;
    public Context mContext;
    private Dialog dialog_loading;
    private ImmersionBar mImmersionBar;

    private TSIosDialog iosDialog;

    private String roomId = "-1";

    private boolean isFirstVisible = true;//当前Fragment是否是首次可见

    public LanguageManager languageManager;

    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mContentView = inflater.inflate(setLayoutresourceid(), container, false);
        mContext = getActivity();
        languageManager = LanguageManager.getInstance(mContext);
        // 通过反射获取 ViewBinding 实例
        binding = inflateViewBinding(inflater);  // 仅传递 inflater 参数
        ButterKnife.bind(this, mContentView);
        mImmersionBar = ImmersionBar.with(this);
        init();
        if (binding != null) {
            return binding.getRoot();
        }
        return mContentView;
    }


    protected abstract T inflateViewBinding(LayoutInflater inflater);

    @Override
    public void setBarDark(boolean isDark) {
        if (mImmersionBar != null) {
            mImmersionBar.statusBarDarkFont(isDark);  //状态栏字体是深色，不写默认为亮色, true 深色
            mImmersionBar.navigationBarDarkIcon(isDark); //导航栏图标是深色，不写默认为亮色
            mImmersionBar.init();
        }
    }

    public void titleBarMarginTop(View view) {
        mImmersionBar.titleBarMarginTop(view);
        mImmersionBar.init();
    }


    /**
     * 错误提示
     *
     * @param msg  提示信息
     * @param type 提示类型 1:居中toast  2:底部toast  3:dialog
     */
    @Override
    public void baseError(String msg, int sequent, int type) {
        loge("测试错误：" + msg + "   sequen：" + sequent);
        hideLoading();
        switch (type) {
            case 1:
                showMsg(msg);
                break;
            case 2:
                if (getActivity() == null || getActivity().isFinishing() || getActivity().isDestroyed()) {
                    return;
                }
                ToastUtils.showToastBottom(mContext, msg);
                break;
            case 3:
                showTsDialog(msg, true);
                break;
        }
    }

    @Override
    public void baseError(String msg, int sequent) {
        baseError(msg, sequent, 1);
    }


    public void showTsDialog(String progressMsg, boolean canCancel) {
        hideTsDialog();
        if (getActivity() == null || getActivity().isFinishing()) {
            return;
        }
        iosDialog = new TSIosDialog(mContext, canCancel, progressMsg);
        iosDialog.setLeftText("确定");
        iosDialog.setRightText("取消");
        iosDialog.setOnCenterItemClickListener(new TSIosDialog.OnCenterItemClickListener() {
            @Override
            public void onCenterItemClick(TSIosDialog dialog, View view) {
                if (view.getId() == R.id.dialog_ios_bt_ok) {
                    iosDialog.dismiss();
                } else {
                    iosDialog.dismiss();
                }
            }
        });
        iosDialog.show();
    }

    public void hideTsDialog() {
        if (getActivity() == null || getActivity().isFinishing()) {
            return;
        }
        if (iosDialog != null && iosDialog.isShowing()) {
            if (!getActivity().isDestroyed()) {
                iosDialog.dismiss();
            }
            iosDialog = null;
        }
    }


    @Override
    public void onResume() {
        super.onResume();
        if (!isHidden() && isFirstVisible && isResumed()) {
            isFirstVisible = false;
            isFirstVisible();
        }
    }

    /**
     * 首次可见
     */
    public void isFirstVisible() {

    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onStop() {
        super.onStop();
        hideLoading();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        initView();
    }


    @Override
    public void initView() {

    }


    @Override
    public void init() {

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    public View getContentView() {
        return mContentView;
    }

    public Context getMContext() {
        return mContext;
    }

    @Override
    public abstract int setLayoutresourceid();

    @Override
    public void loge(String log) {
        Logger.e(log);
    }

    @Override
    public void showLoading(int strRec) {
        showLoading(getResources().getString(strRec), true);
    }

    @Override
    public void showLoading(String progressMsg, boolean canCancel) {
        if (!isAdded() || getActivity() == null) {
            return;
        }
        hideLoading();
        dialog_loading = DialogUtils.getInstant().getLoadDialog(getMContext(), progressMsg, canCancel);

    }

    @Override
    public void showLoading(int strRec, boolean canCancel) {
        showLoading(getResources().getString(strRec), canCancel);
    }


    @Override
    public void hideLoading() {
        if (dialog_loading != null && dialog_loading.isShowing()) {
            dialog_loading.dismiss();
            dialog_loading = null;
        }
    }

    @Override
    public void showMsg(String msg) {
//        Toast toast = Toast.makeText(getMContext(), msg, Toast.LENGTH_LONG);
//        toast.setGravity(Gravity.CENTER, 0, 0);
//        toast.show();

        ToastUtils.showToast(msg);

    }

    public void showMsg(String msg, Snackbar.Callback callback) {
        ToastUtils.showToast(msg, callback);
    }

    @Override
    public void openActivity(Class<?> pClass) {
        startActivity(new Intent(getMContext(), pClass));
    }

    @Override
    public void openActivity(Class<?> pClass, Bundle pBundle) {
        Intent intent = new Intent(getMContext(), pClass);
        intent.putExtras(pBundle);
        startActivity(intent);
    }


    @Override
    public void openIntentActivity(Class<?> pClass, Intent intent) {
        intent.setClass(getMContext(), pClass);
        startActivity(intent);
    }

    public void openIntentActivity(Intent intent) {
        startActivity(intent);
    }

    /**
     * 圆形图片设置
     *
     * @param url
     * @param view
     */
    public void glideCircle(String url, ImageView view) {
        Glide.with(this).load(url).error(R.mipmap.ic_launcher_round).placeholder(R.mipmap.ic_launcher_round).circleCrop().into(view);
    }

    /**
     * 普通图片设置
     *
     * @param url
     * @param view
     */
    public void glideNom(String url, ImageView view) {
        Glide.with(this).load(url).error(R.mipmap.ic_launcher_round).placeholder(R.mipmap.ic_launcher_round).into(view);
    }


}
