package top.allone.app.rfid_demo.ui.customview;

import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentActivity;

import java.io.File;


import top.allone.app.rfid_demo.R;
import top.allone.app.rfid_demo.bean.VersionBean;
import top.allone.app.rfid_demo.utils.baseutils.TimeTools;
import top.allone.app.rfid_demo.utils.baseutils.ToastUtils;
import top.allone.app.rfid_demo.utils.upApp.AppUpdater;
import top.allone.app.rfid_demo.utils.upApp.AppUtils;
import top.allone.app.rfid_demo.utils.upApp.IDownloadCallback;
import top.allone.app.rfid_demo.utils.upApp.SeekBarCustom;
import top.allone.app.mylibrary.util.ActUtil;

public class UpdateVersionShowDialog extends DialogFragment {
    private static final String TAG = "UpdateVersionShowDialog";

    private static final String KEY_APP_VERSION_INFO_BEAN = "app_version_info_bean";

    //    private View v;
    private SeekBarCustom seekBar;
    private LinearLayout tv_up_ttttt;
    private TextView tvCode, tvCode2;

    private IDownloadCallback iDownloadCallback = new IDownloadCallback() {
        @Override
        public void onSuccess(File apkFile) {
//            v.setEnabled(true);
//            dismiss();
            //下载成功
            Log.d(TAG, "success = " + apkFile.getAbsolutePath());
//                        //TODO check MD5
//                        String fileMd5 = AppUtils.getFileMd5(targetFile);
//                        Log.d(TAG, "md5 = " + fileMd5);

//                        if (fileMd5 != null && fileMd5.equals(appVersionInfoBean.getMd5())) {
//                            //校验成功，安装
//                            Toast.makeText(getActivity(), "开始安装", Toast.LENGTH_SHORT).show();
//
            AppUtils.installApk(ActUtil.getInstance().getTopActivity(), apkFile);
//                        } else {
//                            Toast.makeText(getActivity(), "md5检测失败", Toast.LENGTH_SHORT).show();
//                        }
        }

        @Override
        public void progress(int progress) {
            Log.d(TAG, "progress = " + progress);
            seekBar.setProgress(progress);
//                        tvUpdate.setText(progress + "%");
        }

        @Override
        public void onFailure(Throwable throwable) {
//            v.setEnabled(true);
            tv_up_ttttt.setVisibility(View.VISIBLE);

            throwable.printStackTrace();
            ToastUtils.showToast("文件下载失败,请检查网络后重试");

        }
    };

    /**
     * 版本更新信息bean，由show方法传入
     */
    private VersionBean appVersionInfoBean;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Bundle arguments = getArguments();
        if (arguments != null) {
            appVersionInfoBean = (VersionBean) arguments.getSerializable(KEY_APP_VERSION_INFO_BEAN);
            if (appVersionInfoBean == null) {
                return;
            }
            setCancelable(appVersionInfoBean.getForceUpdate() == 0 ? false : true);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_update_app_version, container, false);
        bindView(view);
        return view;
    }

    private void bindView(View view) {
        TextView tvContent = view.findViewById(R.id.tv_content);
        final TextView tvUpdate = view.findViewById(R.id.tv_update);
        seekBar = view.findViewById(R.id.seekbar_up);
        tv_up_ttttt = view.findViewById(R.id.ll_up_tttttt);
        tvCode = view.findViewById(R.id.tv_appup_code1);
        tvCode2 = view.findViewById(R.id.tv_appup_code2);

        tvCode.setText(appVersionInfoBean.getVersionNum() + "");
        tvCode2.setText("新版本 v" + appVersionInfoBean.getVersionCode());
        if (appVersionInfoBean.getForceUpdate() == 0) {
            view.findViewById(R.id.tv_cancel).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dismiss();
                }
            });
            view.findViewById(R.id.tv_up_cancel).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dismiss();
                }
            });
        } else {
            view.findViewById(R.id.tv_cancel).setVisibility(View.GONE);
        }

        tvContent.setText(appVersionInfoBean.getVersionDesc());
//        tvContent.setText("优化用户体验");

        tvUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View v) {
                v.setEnabled(false);
                if (getActivity() == null) {
                    return;
                }
                //安装包的下载地址,选择getCacheDir路径，可以避免存储权限的处理
                final File targetFile = new File(getActivity().getCacheDir(), TimeTools.getNowTime("yyyyMMddHHmmss") + "_ai_school.apk");
                view.findViewById(R.id.ll_up).setVisibility(View.GONE);
                view.findViewById(R.id.ll_up2).setVisibility(View.VISIBLE);
                tv_up_ttttt.setVisibility(View.GONE);
                AppUpdater.getInstance().getINetManager().download(appVersionInfoBean.getHttpUrl(), targetFile, iDownloadCallback, UpdateVersionShowDialog.this);
            }
        });

        view.findViewById(R.id.tv_up_ok).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (getActivity() == null) {
                    return;
                }
                final File targetFile = new File(getActivity().getCacheDir(), TimeTools.getNowTime("yyyyMMddHHmmss") + "_ai_school.apk");
                tv_up_ttttt.setVisibility(View.GONE);
                AppUpdater.getInstance().getINetManager().download(appVersionInfoBean.getHttpUrl(), targetFile, iDownloadCallback, UpdateVersionShowDialog.this);
            }
        });


    }

    @Override
    public void onStart() {
        super.onStart();
        Window window = getDialog().getWindow();
        WindowManager.LayoutParams params = window.getAttributes();
        params.gravity = Gravity.CENTER;
        params.width = WindowManager.LayoutParams.MATCH_PARENT;
        window.setAttributes(params);
//        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
//        window.setDimAmount(0f);
//        getDialog().requestWindowFeature(Window.FEATURE_NO_TITLE);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

//        getDialog().requestWindowFeature(Window.FEATURE_NO_TITLE);
//        getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
    }

    @Override
    public void onDismiss(@NonNull DialogInterface dialog) {
        super.onDismiss(dialog);

        Log.d("tag", "onDismiss: ");
        AppUpdater.getInstance().getINetManager().cancel(this);
    }

    public static void show(FragmentActivity fragmentActivity, VersionBean appVersionInfoBean) {
        Bundle bundle = new Bundle();
        bundle.putSerializable(KEY_APP_VERSION_INFO_BEAN, appVersionInfoBean);

        UpdateVersionShowDialog updateVersionShowDialog = new UpdateVersionShowDialog();
        updateVersionShowDialog.setArguments(bundle);

        updateVersionShowDialog.show(fragmentActivity.getSupportFragmentManager(), "updateVersionShowDialog");
    }
}