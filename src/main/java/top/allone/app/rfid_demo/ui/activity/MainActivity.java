package top.allone.app.rfid_demo.ui.activity;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;

import cn.hutool.core.util.StrUtil;
import io.netty.channel.Channel;
import top.allone.app.rfid_demo.R;
import top.allone.app.rfid_demo.base.BaseActivity;
import top.allone.app.rfid_demo.databinding.ActivitySelfCheckoutBinding;
import top.allone.app.rfid_demo.service.NettyClientService;
import top.allone.app.rfid_demo.service.NettyServerService;
import top.allone.app.rfid_demo.ui.activity.BjActivity;
import top.allone.app.rfid_demo.ui.activity.ZhActivity;
import top.allone.app.rfid_demo.utils.LanguageManager;
import top.allone.app.rfid_demo.utils.baseutils.CommoUtil;
import top.allone.app.rfid_demo.utils.baseutils.ToastUtils;
import top.allone.app.rfid_demo.utils.tcp.MessageHandler;
import top.allone.app.rfid_demo.utils.tcp.NettyTcpClient;
import top.allone.app.rfid_demo.utils.tcp.NettyTcpServer;
import top.allone.app.rfid_demo.utils.tcp.ServerMessageHandler;
import top.allone.app.mylibrary.util.AndroidUtil;
import top.allone.app.mylibrary.util.LogUtil;
import top.allone.app.mylibrary.util.SpUtil;

public class MainActivity extends BaseActivity<ActivitySelfCheckoutBinding> {
    private LanguageManager languageManager;


    @Override
    public int setLayoutresourceid() {
        return R.layout.activity_self_checkout;
    }

    @Override
    protected ActivitySelfCheckoutBinding inflateViewBinding(LayoutInflater inflater) {
        return ActivitySelfCheckoutBinding.inflate(inflater);
    }

    @Override
    public void init() {
        super.init();
        SpUtil.put("set_ip", "shatespy.hikborei.net");
        SpUtil.put("set_port", "8087");
        languageManager = LanguageManager.getInstance(this);
        setupLanguageSpinner();

    }

    @Override
    protected void onResume() {
        super.onResume();
        setIp();

    }

    private void setIp() {
        String localIP = CommoUtil.getIPAddress(this);

        String datas = "LocalIP：" + localIP + "\n" + "set_ip:" + SpUtil.get("set_ip", "") + "\n" + "set_port:" + SpUtil.get("set_port", "");
        LogUtil.e(datas);
        binding.tvLocalIp.setText(datas);
    }

    /**
     * 启动Netty服务器服务
     */
    private void startNettyServerService() {
        Intent serviceIntent = new Intent(this, NettyServerService.class);
        startService(serviceIntent);
    }


    /**
     * 停止Netty服务器服务
     */
    private void stopNettyServerService() {
        Intent serviceIntent = new Intent(this, NettyServerService.class);
        stopService(serviceIntent);
    }


    /**
     * 配置语言选择器
     * 设置当前选中的语言选项
     */
    private void setupLanguageSpinner() {
        int currentPosition = languageManager.getLanguagePosition();
        binding.spinnerLanguage.setSelection(currentPosition, false);
    }

    /**
     * 重新创建Activity
     * 用于语言切换后刷新界面
     */
    private void recreateActivity() {
        ToastUtils.showToast(getString(R.string.language_changed));
        // 使用Intent重新启动Activity，避免recreate()可能带来的问题
        Intent intent = getIntent();
        finish();
        startActivity(intent);
        // 添加过渡动画，使切换更平滑
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override
    public void initListener() {
        super.initListener();
        binding.llZh.setOnClickListener(v -> {
            if (StrUtil.isEmpty(SpUtil.get("set_ip", "")) || StrUtil.isEmpty(SpUtil.get("set_port", ""))) {
                AndroidUtil.toast(getString(R.string.set_ip_port));
                return;
            }
            openActivity(ZhActivity.class);

        });
        binding.llTh.setOnClickListener(v -> {
            if (StrUtil.isEmpty(SpUtil.get("set_ip", "")) || StrUtil.isEmpty(SpUtil.get("set_port", ""))) {
                AndroidUtil.toast(getString(R.string.set_ip_port));
                return;
            }
            openActivity(top.allone.app.rfid_demo.ui.activity.TuiActivity.class);
        });
        binding.llBj.setOnClickListener(v -> {
            if (StrUtil.isEmpty(SpUtil.get("set_ip", "")) || StrUtil.isEmpty(SpUtil.get("set_port", ""))) {
                AndroidUtil.toast(getString(R.string.set_ip_port));
                return;
            }
            openActivity(BjActivity.class);
        });

        binding.tvSet.setOnClickListener(v -> {
            showSetview();
        });

        binding.page.setOnClickListener(v -> {
            if (binding.llSet.getVisibility() == View.VISIBLE) {
                binding.llSet.setVisibility(View.GONE);
            }
        });
        binding.btSave.setOnClickListener(v -> {
            String ip = binding.etIp.getText().toString();
            SpUtil.put("set_ip", ip);
            String port = binding.etPort.getText().toString();
            SpUtil.put("set_port", port);

            binding.llSet.setVisibility(View.GONE);
            setIp();
        });

        binding.spinnerLanguage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String languageCode = languageManager.getLanguageCodeFromPosition(position);
                if (!languageCode.equals(languageManager.getLanguage())) {
                    languageManager.setLanguage(languageCode);
                    // 延迟执行语言切换，确保Spinner操作完成
                    binding.spinnerLanguage.post(new Runnable() {
                        @Override
                        public void run() {
                            recreateActivity();
                        }
                    });
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void showSetview() {

        binding.llSet.setVisibility(View.VISIBLE);
    }

    @Override
    public void initData() {
        super.initData();

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // 屏幕方向改变时，不重新创建Activity
        // 只有在语言切换时才重新创建Activity
        // 重新应用语言设置
        languageManager.applyLanguage(this);
    }
}