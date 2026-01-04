package top.allone.app.rfid_demo.ui.activity;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.view.LayoutInflater;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import top.allone.app.rfid_demo.R;
import top.allone.app.rfid_demo.base.BaseActivity;
import top.allone.app.rfid_demo.bean.GoodsBean;
import top.allone.app.rfid_demo.common.MyUrl;
import top.allone.app.rfid_demo.databinding.ActivityOutGoodsBinding;
import top.allone.app.rfid_demo.databinding.ActivityZiZhushouyinBinding;
import top.allone.app.rfid_demo.service.NettyClientService;
import top.allone.app.rfid_demo.ui.adapter.GoodsAdapter;
import top.allone.app.rfid_demo.ui.customview.TSIosDialog;
import top.allone.app.rfid_demo.utils.tcp.MessageHandler;
import top.allone.app.mylibrary.util.AndroidUtil;
import top.allone.app.mylibrary.util.JsonUtil;
import top.allone.app.mylibrary.util.LogUtil;
import top.allone.app.mylibrary.util.SpUtil;
import top.allone.app.mylibrary.util.http.HttpMode;
import top.allone.app.mylibrary.util.http.HttpSender;
import top.allone.app.mylibrary.util.http.callback.StringCallback;

public class TuiActivity extends BaseActivity<ActivityOutGoodsBinding> {
    private List<GoodsBean> goodsList = new ArrayList<>();
    private GoodsAdapter goodsAdapter;

    // Netty客户端服务相关
    private NettyClientService nettyClientService;
    private boolean isClientServiceBound = false;
    private Disposable countdownDisposable;

    @Override
    public int setLayoutresourceid() {
        return R.layout.activity_out_goods;
    }

    @Override
    protected ActivityOutGoodsBinding inflateViewBinding(LayoutInflater inflater) {
        return ActivityOutGoodsBinding.inflate(inflater);
    }

    @Override
    public void init() {
        super.init();
        binding.goodsTotal.tvCancel.setBackgroundResource(R.drawable.bg_12_radius_stroke_grey);
        binding.goodsTotal.tvCheckout.setBackgroundResource(R.drawable.bg_12_radius_stroke_green);
        binding.goodsTotal.tvCheckout.setText(getResources().getString(R.string.goods_out_goods));

        // 绑定Netty客户端服务
        bindNettyClientService();
    }


    @Override
    public void initData() {
        super.initData();

        binding.ryGoods.setLayoutManager(new LinearLayoutManager(this));
        binding.ryGoods.setAdapter(goodsAdapter = new GoodsAdapter(R.layout.item_goods, goodsList));
    }

    @Override
    public void initListener() {
        super.initListener();
        binding.tvBack.setOnClickListener(v -> finishThis());
        binding.goodsTotal.tvCancel.setOnClickListener(v -> finishThis());
        binding.goodsTotal.tvCheckout.setOnClickListener(v -> showSu());
    }

    private void showSu() {
        if (CollUtil.isEmpty(goodsList)) {
            AndroidUtil.toast(getResources().getString(R.string.goods_empty_tips));
            return;
        }
        TSIosDialog iosDialog = new TSIosDialog(this, true, getResources().getString(R.string.tips_shop_out), getResources().getString(R.string.sure), getResources().getString(R.string.goods_out_tips));
        iosDialog.setOnCenterItemClickListener(new TSIosDialog.OnCenterItemClickListener() {
            @Override
            public void onCenterItemClick(TSIosDialog dialog, View view) {
                switch (view.getId()) {
                    case R.id.dialog_ios_bt_ok:
//                        // 示例：点击确定时发送数据到服务端
//                        sendDataToServer("支付成功确认");
                        endScan("2");
                        finishThis();
                        iosDialog.dismiss();
                        break;
                }
            }
        });
        iosDialog.show();
    }

    /**
     * 发送数据到服务端
     *
     * @param message 要发送的消息
     */
    private void sendDataToServer(String message) {
        if (isClientServiceBound && nettyClientService != null) {
            nettyClientService.sendMessage(message);
            LogUtil.e("发送消息到服务端: " + message);
        } else {
            LogUtil.e("Netty客户端服务未连接，无法发送消息");
            // 尝试重新连接
            bindNettyClientService();
        }
    }


    /**
     * 设置消息处理器
     */
    private void setMessageHandler() {
        if (isClientServiceBound && nettyClientService != null) {
            nettyClientService.setMessageHandler(new MessageHandler() {
                @Override
                public void onMessageReceived(String message) {
                    LogUtil.e("收到服务端消息: " + message);
                    runOnUiThread(() -> {
                        try {
                            if (StrUtil.isNotEmpty(message)) {
                                goodsList = JsonUtil.json2List(message, GoodsBean.class);
                                if (CollUtil.isNotEmpty(goodsList))
                                    goodsAdapter.setNewInstance(goodsList);
                                double totalPrice = 0;
                                for (GoodsBean goodsBean : goodsList) {
                                    totalPrice = totalPrice + (NumberUtil.isNumber(goodsBean.getPrice()) ? NumberUtil.parseDouble(goodsBean.getPrice()) * goodsBean.getQuantity() : 0);
                                }
                                binding.goodsTotal.tvTotalP.setText("$" + totalPrice);
                            }
                        } catch (Exception e) {
                            LogUtil.e("解析数据异常：" + e.getMessage());
                        }

                    });
                }

                @Override
                public void onConnected() {
                    LogUtil.e("客户端连接成功");
                    startScan();
//                    startCountdown();
                    runOnUiThread(() -> {
                        // 在这里更新UI，比如更新连接状态
                    });
                }

                @Override
                public void onDisconnected() {
                    LogUtil.e("客户端断开连接");
                    runOnUiThread(() -> {
                        // 在这里更新UI，比如更新连接状态
                    });
                    bindNettyClientService();
                }

                @Override
                public void onException(Throwable throwable) {
                    LogUtil.e("客户端异常: " + throwable.getMessage());
                    runOnUiThread(() -> {
                        // 在这里处理异常，比如显示错误信息
                    });
                }
            });
        }
    }

    private void startCountdown() {
        countdownDisposable = Observable.intervalRange(0, 20, 0, 1, TimeUnit.SECONDS)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        remainingTime -> {
                            long timeLeft = 20 - remainingTime;

                            binding.tvOut.setText(getString(R.string.se_out) + timeLeft);
                            if (timeLeft == 1) {
                                // 倒计时结束
                                finishThis();
                            }
                        }
                );
    }

    private void startScan() {
        HttpSender.getInstance()
                .setUrl(MyUrl.startBack)
                .setHttpMode(HttpMode.GET)
                .setCallback(new StringCallback() {
                    @Override
                    public void onResponse(String response) {
                        super.onResponse(response);
                        LogUtil.e("获取的数据：" + response);
                        if (StrUtil.isBlank(response)) return;


                    }

                    @Override
                    public void onAfter() {
                        super.onAfter();
                        LogUtil.e("获取的数据：" + "onAfter");
                    }


                }).send();
    }

    /**
     * 绑定Netty客户端服务
     */
    private void bindNettyClientService() {
        Intent intent = new Intent(this, NettyClientService.class);
        // 先启动服务
        intent.putExtra("host", (String) SpUtil.get("set_ip", "127.0.0.1"));
        intent.putExtra("port", NumberUtil.parseInt(SpUtil.get("set_port")));

        LogUtil.e("当前ip=" + SpUtil.get("set_ip", "127.0.0.1") + ":" + NumberUtil.parseInt(SpUtil.get("set_port")));
        startService(intent);

        // 再绑定服务
        bindService(intent, clientServiceConnection, BIND_AUTO_CREATE);
    }

    // 服务连接
    private ServiceConnection clientServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            NettyClientService.LocalBinder binder = (NettyClientService.LocalBinder) service;
            nettyClientService = binder.getService();
            isClientServiceBound = true;
            LogUtil.e("Netty客户端服务已连接");

            // 服务连接成功后设置消息处理器
            setMessageHandler();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            isClientServiceBound = false;
            LogUtil.e("Netty客户端服务已断开");
        }
    };

    @Override
    protected void onPause() {
        super.onPause();
        endScan("1");
    }

    private void endScan(String type) {
        Map<String, String> map = new HashMap<>();
        map.put("type", type);
        HttpSender.getInstance()
                .setUrl(MyUrl.endBack)
                .setObj(map)
                .setHttpMode(HttpMode.GET)
                .setCallback(new StringCallback() {
                    @Override
                    public void onResponse(String response) {
                        super.onResponse(response);
                        LogUtil.e("获取的数据：" + response);
                        if (StrUtil.isBlank(response)) return;


                    }

                    @Override
                    public void onAfter() {
                        super.onAfter();
                        LogUtil.e("获取的数据：" + "onAfter");
                    }


                }).send();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (countdownDisposable != null && !countdownDisposable.isDisposed()) {
            countdownDisposable.dispose();
        }
        // 解绑服务
        if (isClientServiceBound) {
            unbindService(clientServiceConnection);
            isClientServiceBound = false;
        }
    }
}
