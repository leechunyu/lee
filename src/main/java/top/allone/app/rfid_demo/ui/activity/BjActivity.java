package top.allone.app.rfid_demo.ui.activity;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.res.AssetFileDescriptor;
import android.os.IBinder;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import top.allone.app.rfid_demo.R;
import top.allone.app.rfid_demo.base.BaseActivity;
import top.allone.app.rfid_demo.bean.GoodsBean;
import top.allone.app.rfid_demo.common.MyUrl;
import top.allone.app.rfid_demo.databinding.ActivityBjGoodsBinding;
import top.allone.app.rfid_demo.databinding.ActivityOutGoodsBinding;
import top.allone.app.rfid_demo.service.NettyClientService;
import top.allone.app.rfid_demo.ui.activity.AudioPlayer;
import top.allone.app.rfid_demo.ui.adapter.GoodsBjAdapter;
import top.allone.app.rfid_demo.ui.customview.TSIosDialog;
import top.allone.app.rfid_demo.utils.AudioUtil;
import top.allone.app.rfid_demo.utils.tcp.MessageHandler;
import top.allone.app.mylibrary.util.AndroidUtil;
import top.allone.app.mylibrary.util.JsonUtil;
import top.allone.app.mylibrary.util.LogUtil;
import top.allone.app.mylibrary.util.SpUtil;
import top.allone.app.mylibrary.util.http.HttpMode;
import top.allone.app.mylibrary.util.http.HttpSender;
import top.allone.app.mylibrary.util.http.callback.StringCallback;

public class BjActivity extends BaseActivity<ActivityBjGoodsBinding> {
    private List<GoodsBean> goodsList = new ArrayList<>();
    private GoodsBjAdapter goodsAdapter;

    private NettyClientService nettyClientService;
    private boolean isClientServiceBound = false;

    private AudioPlayer audioPlayer;

    @Override
    public int setLayoutresourceid() {
        return R.layout.activity_bj_goods;
    }

    @Override
    protected ActivityBjGoodsBinding inflateViewBinding(LayoutInflater inflater) {
        return ActivityBjGoodsBinding.inflate(inflater);
    }

    @Override
    public void init() {
        super.init();
// 绑定Netty客户端服务
        bindNettyClientService();
        initAudioPlayer();
    }

    private void initAudioPlayer() {
        audioPlayer = new AudioPlayer();

        audioPlayer.setAudioPath("你的音频文件路径"); // 例如: "/sdcard/music/sample.mp3"

        audioPlayer.setOnPlaybackListener(new AudioPlayer.OnPlaybackListener() {
            @Override
            public void onPrepared() {
                runOnUiThread(() -> {

                });
            }

            @Override
            public void onCompletion() {
                runOnUiThread(() -> {
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                });
            }

            @Override
            public void onProgress(int currentPosition, int duration) {
                // 进度更新已在Handler中处理
            }
        });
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
    public void initData() {
        super.initData();
        binding.ryGoods.setLayoutManager(new LinearLayoutManager(this));
        binding.ryGoods.setAdapter(goodsAdapter = new GoodsBjAdapter(R.layout.item_bj_goods, goodsList));
        getCallList();
    }

    private void getCallList() {
        Map<String, String> map = new HashMap<>();
        HttpSender.getInstance()
                .setUrl(MyUrl.getCallList)
                .setObj(map)
                .setHttpMode(HttpMode.GET)
                .setCallback(new StringCallback() {
                    @Override
                    public void onResponse(String response) {
                        super.onResponse(response);
                        LogUtil.e("获取的数据：" + response);
                        if (StrUtil.isBlank(response)) return;

                        goodsList = JsonUtil.json2List(response, GoodsBean.class);
                        goodsAdapter.setNewInstance(goodsList);

                    }

                    @Override
                    public void onAfter() {
                        super.onAfter();
                        LogUtil.e("获取的数据：" + "onAfter");
                    }


                }).send();
    }

    @Override
    public void initListener() {
        super.initListener();
        binding.tvBack.setOnClickListener(v -> finishThis());

    }

    /**
     * 设置消息处理器
     */
    List<GoodsBean> goods;

    private void setMessageHandler() {
        if (isClientServiceBound && nettyClientService != null) {
            nettyClientService.setMessageHandler(new MessageHandler() {
                @Override
                public void onMessageReceived(String message) {
                    LogUtil.e("收到服务端消息: " + message);
                    runOnUiThread(() -> {
                        try {
                            if (StrUtil.isNotEmpty(message)) {
//                                goodsList = JsonUtil.json2List(message, GoodsBean.class);
//                                if (CollUtil.isNotEmpty(goodsList))
//                                    goodsAdapter.setNewInstance(goodsList);
//                                double totalPrice = 0;
//                                for (GoodsBean goodsBean : goodsList) {
//                                    totalPrice = totalPrice + (NumberUtil.isNumber(goodsBean.getPrice()) ? NumberUtil.parseDouble(goodsBean.getPrice()) * goodsBean.getQuantity() : 0);
//                                }
                                goods = JsonUtil.json2List(message, GoodsBean.class);
                                if (CollUtil.isNotEmpty(goods)) {
                                    if (!AudioUtil.isPlaying()) {
                                        AudioUtil.playBaoJingWithTimeout(BjActivity.this);
//                                        AudioUtil.playBaoJing(BjActivity.this);
                                    }
                                    goodsList.addAll(0, goods);
//                                List<GoodsBean> list = new ArrayList<>();
//                                list.addAll(goods);
//                                list.addAll(goodsList);
                                    goodsAdapter.notifyDataSetChanged();
                                }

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

    private void startScan() {
        HttpSender.getInstance()
                .setUrl(MyUrl.startBbj)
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
    protected void onPause() {
        super.onPause();
        endScan("1");
        if (AudioUtil.isPlaying()) {
            AudioUtil.pauseBaoJing();
        }
    }

    private void endScan(String type) {
        Map<String, String> map = new HashMap<>();
        map.put("type", type);
        HttpSender.getInstance()
                .setUrl(MyUrl.endBbj)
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
        AudioUtil.release();

        // 解绑服务
        if (isClientServiceBound) {
            unbindService(clientServiceConnection);
            isClientServiceBound = false;
        }

        if (audioPlayer != null) {
            audioPlayer.release();
        }
    }
}
