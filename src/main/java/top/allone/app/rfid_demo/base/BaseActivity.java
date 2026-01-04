package top.allone.app.rfid_demo.base;

import static com.luck.picture.lib.config.SelectMimeType.ofImage;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;
import androidx.viewbinding.ViewBinding;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.snackbar.Snackbar;
import com.gyf.immersionbar.ImmersionBar;
import com.luck.picture.lib.basic.PictureSelector;
import com.luck.picture.lib.interfaces.OnResultCallbackListener;

import org.greenrobot.eventbus.EventBus;

import butterknife.ButterKnife;
import pub.devrel.easypermissions.AfterPermissionGranted;
import pub.devrel.easypermissions.EasyPermissions;

import top.allone.app.rfid_demo.MyApplication;
import top.allone.app.rfid_demo.R;
import top.allone.app.rfid_demo.ui.customview.BaseEtDialog;
import top.allone.app.rfid_demo.ui.customview.TSIosDialog;
import top.allone.app.rfid_demo.utils.LanguageManager;
import top.allone.app.rfid_demo.utils.baseutils.CommoUtil;
import top.allone.app.rfid_demo.utils.baseutils.DialogUtils;
import top.allone.app.rfid_demo.utils.baseutils.RfidUtil;
import top.allone.app.rfid_demo.utils.baseutils.ToastUtils;
import top.allone.app.mylibrary.util.ActUtil;


public abstract class BaseActivity<T extends ViewBinding> extends FragmentActivity implements top.allone.app.rfid_demo.base.IBase {


    private Dialog dialog_loading;
    private TSIosDialog iosDialog;
    private boolean isOnResume = false;
    private ImmersionBar mImmersionBar;

    /**
     * 请求打开蓝牙
     */
    private static final int REQUEST_ENABLE_BLUETOOTH = 100;
    /**
     * 权限请求码
     */
    public static final int REQUEST_PERMISSION_CODE = 9527;

    protected T binding;

    private LanguageManager languageManager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        languageManager = LanguageManager.getInstance(this);

        // 根据语言设置布局方向
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            if (languageManager.isRTL()) {
                getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            } else {
                getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            }
        }

        super.onCreate(savedInstanceState);
        if (setLayoutresourceid() != -1) {
            setContentView(setLayoutresourceid());
        }
        binding = inflateViewBinding(LayoutInflater.from(this));
        setContentView(binding.getRoot());
        ButterKnife.bind(this);
        ActUtil.getInstance().addActivity(this);
        mImmersionBar = ImmersionBar.with(this);
        mImmersionBar.statusBarDarkFont(true);  //状态栏字体是深色，不写默认为亮色
        mImmersionBar.navigationBarDarkIcon(true); //导航栏图标是深色，不写默认为亮色
        mImmersionBar.init();

        init();
        initData();
        initListener();
//        if (!EventBus.getDefault().isRegistered(this)) {
//            EventBus.getDefault().register(this);
//        }
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        LanguageManager languageManager = LanguageManager.getInstance(newBase);
        Context languageContext = languageManager.createLanguageContext(newBase);
        super.attachBaseContext(languageContext);
    }

    /**
     * 在配置更改时更新语言设置
     * 确保在屏幕旋转或语言切换时正确应用语言
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // 重新应用语言设置
        languageManager.applyLanguage(this);
    }

    @Override
    protected void onResume() {
        super.onResume();

        isOnResume = true;

    }


    @Override
    protected void onPause() {
        super.onPause();
        isOnResume = false;
        hideLoading();
//        FloatingView.get().detach(this);
    }


    @Override
    public abstract int setLayoutresourceid();

    protected abstract T inflateViewBinding(LayoutInflater inflater);

    @Override
    public void init() {

    }

    @Override
    public void initData() {

    }

    @Override
    public void initListener() {

    }

    protected Activity getContext() {
        return this;
    }

    @Override
    public void setBarDark(boolean isDark) {
        mImmersionBar.statusBarDarkFont(isDark);  //状态栏字体是深色，不写默认为亮色, true 深色
        mImmersionBar.navigationBarDarkIcon(isDark); //导航栏图标是深色，不写默认为亮色
        mImmersionBar.init();
    }

    @Override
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
        hideLoading();
        switch (type) {
            case 1:
                showMsgCenter(msg);
                break;
            case 2:
                if (this.isFinishing() || this.isDestroyed()) {
                    return;
                }
                ToastUtils.showToastBottom(this, msg);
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


    protected MyApplication application() {
        return (MyApplication) getApplicationContext();
    }

    @Override
    public void showLoading(int strRec) {
        showLoading(getResources().getString(strRec), true);
    }

    @Override
    public void showLoading(String progressMsg, boolean canCancel) {
        hideLoading();
        if (this.isFinishing()) {
            return;
        }
        dialog_loading = DialogUtils.getInstant().getLoadDialog(this, progressMsg, canCancel);
    }

    public void showTsDialog(String progressMsg, boolean canCancel) {
        hideTsDialog();
        if (this.isFinishing()) {
            return;
        }
        iosDialog = new TSIosDialog(this, canCancel, progressMsg);
        iosDialog.setLeftText("确定");
        iosDialog.setRightText("取消");
        iosDialog.setLeftGone(false);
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

    public void showTsDialog(String progressMsg, boolean canCancel, boolean isGone) {
        hideTsDialog();
        if (this.isFinishing()) {
            return;
        }
        iosDialog = new TSIosDialog(this, canCancel, progressMsg);
        iosDialog.setLeftText("取消");
        iosDialog.setRightText("确定");
        iosDialog.setLeftGone(isGone);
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

    @Override
    public void showLoading(int strRec, boolean canCancel) {
        showLoading(getResources().getString(strRec), canCancel);
    }


    public void hideTsDialog() {
        if (this.isFinishing()) {
            return;
        }
        if (iosDialog != null && iosDialog.isShowing()) {
            if (!isDestroyed()) {
                iosDialog.dismiss();
            }
            iosDialog = null;
        }
    }

    @Override
    public void hideLoading() {
        if (this.isFinishing()) {
            return;
        }
        if (dialog_loading != null && dialog_loading.isShowing()) {
            if (!isDestroyed()) {
                dialog_loading.dismiss();
            }
            dialog_loading = null;
        }
    }

    public void showMsg(String msg, View view) {
        if (this.isFinishing() || this.isDestroyed()) {
            return;
        }
        ToastUtils.showToast(view, msg);
    }

    @Override
    public void showMsg(String msg) {
        if (this.isFinishing() || this.isDestroyed()) {
            return;
        }
        ToastUtils.showToast(msg);
    }

    public void showMsg(String msg, Snackbar.Callback callback) {
        if (this.isFinishing() || this.isDestroyed()) {
            return;
        }
        ToastUtils.showToast(msg, callback);
    }


    @Override
    public void showMsgCenter(String msg) {
        if (this.isFinishing() || this.isDestroyed()) {
            return;
        }
        ToastUtils.showToast(msg);
    }

    @Override
    public void openActivity(Class<?> pClass) {
        startActivity(new Intent(this, pClass));
    }

    @Override
    public void openActivityAndRResult(Class<?> pClass, int requestCode) {
        Intent intent = new Intent(this, pClass);
        startActivityForResult(intent, requestCode);
    }

    @Override
    public void openActivityIntentAndRResult(Intent intent, int requestCode) {
//        Intent intent = new Intent(this, pClass);
        startActivityForResult(intent, requestCode);
    }

    @Override
    public void openActivity(Class<?> pClass, Bundle pBundle) {
        Intent intent = new Intent(this, pClass);
        intent.putExtras(pBundle);
        startActivity(intent);
    }


    @Override
    public void openIntentActivity(Intent intent) {
        startActivity(intent);
    }

    @Override
    public void openActivityAndClose(Class<?> pClass) {
        openActivity(pClass);
        this.finishThis();
    }

    @Override
    public void openActivityAndClose(Class<?> pClass, Bundle pBundle) {
        openActivity(pClass, pBundle);
        this.finishThis();
    }


    /**
     * 关闭当前页面
     */
    @Override
    public void finishThis() {
        this.finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dialog_loading != null) {
            dialog_loading.dismiss();
        }

        if (RfidUtil.getInstance().isRfiding()) {
            RfidUtil.getInstance().stopRfidScanning();
        }

        binding = null;

        ActUtil.getInstance().killActivity(this);
//        if (EventBus.getDefault().isRegistered(this)) {
//            EventBus.getDefault().unregister(this);
//        }
//        loge("ActivityLifecycle：activity数量：" + ActivityUtil.getInstant().getSize());
    }


    @Override
    public void loge(String log) {
//        Logger.e(log);
    }

    /**
     * 拍照
     */
    public void chooseCamera(int request, OnResultCallbackListener onResultCallbackListener) {
        PictureSelector.create(this)
                .openCamera(ofImage())
                .forResult(onResultCallbackListener);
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

    /**
     * 圆角图片设置
     *
     * @param url
     * @param view
     */
    public void glideGroundNom(String url, ImageView view, int radius) {
//        RoundedCornersTransform cornersTransform = new RoundedCornersTransform(this, CommoUtil.dip2px(this, radius));
//        cornersTransform.setNeedCorner(true, true, true, true);
//        RequestOptions options = new RequestOptions().transform(new CenterCrop(), cornersTransform);
//        Glide.with(this).load(url).error(R.mipmap.ic_launcher_round).placeholder(R.mipmap.ic_launcher_round).apply(options).into(view);
        Glide.with(this)
                .load(url)
                .error(R.mipmap.ic_launcher_round)
                .placeholder(R.mipmap.ic_launcher_round)
                .apply(RequestOptions.bitmapTransform(new RoundedCorners(CommoUtil.dip2px(this, radius)))) // 设置圆角大小
                .into(view);
    }


    /**
     * 放大图片
     *
     * @param pathList 图片地址集合
     * @param position 图片位于第几个从0开始
     */


    //---------------------------蓝牙操作相关----------------------
    //---------------------------蓝牙操作相关----------------------
    //---------------------------蓝牙操作相关----------------------


    /**
     * 请求权限
     */
    @AfterPermissionGranted(REQUEST_PERMISSION_CODE)
    public void requestPermission() {
        String[] perms = {Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT};
        if (EasyPermissions.hasPermissions(this, perms)) {
            //权限通过之后检查有没有打开蓝牙
//            openBluetooth();
        } else {
            // 没有权限
            EasyPermissions.requestPermissions(this, "App需要定位权限", REQUEST_PERMISSION_CODE, perms);
        }
    }

    /**
     * 权限请求结果
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        // 将结果转发给 EasyPermissions

        if (requestCode == REQUEST_PERMISSION_CODE)
            EasyPermissions.onRequestPermissionsResult(REQUEST_PERMISSION_CODE, permissions, grantResults, this);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

    }


    /**
     * 打开蓝牙
     */
    public void openBleDialog() {
        requestPermission();
    }

    @NonNull
    public BaseEtDialog getBasePowerDialog() {
        BaseEtDialog baseCodeDialog = new BaseEtDialog(this, true, "功率", "请输入0-30的数字");
        baseCodeDialog.setOnEtViewListener(new BaseEtDialog.OnEtViewListener() {
            @Override
            public void onEtViewFinish(String etCode) {
                if (etCode != null && etCode.matches("-?\\d+(\\.\\d+)?")) {
                    //是数字
                    RfidUtil.getInstance().setRfidPower(Integer.parseInt(etCode));
                } else {
                    showMsg("请输入0-30的数字");
                }
            }
        });
        return baseCodeDialog;
    }


    protected void goBack() {

    }
}
