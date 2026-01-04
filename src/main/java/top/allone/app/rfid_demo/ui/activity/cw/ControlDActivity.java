package top.allone.app.rfid_demo.ui.activity.cw;


import static com.luck.picture.lib.config.SelectMimeType.ofImage;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.UserManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.viewbinding.ViewBinding;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.listener.OnItemClickListener;
import com.luck.picture.lib.basic.PictureSelector;
import com.luck.picture.lib.config.PictureMimeType;
import com.luck.picture.lib.entity.LocalMedia;
import com.luck.picture.lib.interfaces.OnResultCallbackListener;
import com.lzy.okgo.https.HttpsUtils;
import com.rscja.team.qcom.deviceapi.X;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import io.netty.channel.Channel;
import io.netty.handler.codec.http.HttpUtil;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import okhttp3.Request;
import top.allone.app.rfid_demo.R;
import top.allone.app.rfid_demo.base.BaseActivity;
import top.allone.app.rfid_demo.bean.VersionBean;
import top.allone.app.rfid_demo.common.Constants;
import top.allone.app.rfid_demo.common.MyUrl;
import top.allone.app.rfid_demo.dao.entity.UserEntity;
import top.allone.app.rfid_demo.databinding.ActivityControlDarBinding;
import top.allone.app.rfid_demo.event.NettyServerEvent;
import top.allone.app.rfid_demo.manager.UserEntityManager;
import top.allone.app.rfid_demo.service.NettyClientService;
import top.allone.app.rfid_demo.service.NettyServerService;
import top.allone.app.rfid_demo.ui.customview.UpdateVersionShowDialog;
import top.allone.app.rfid_demo.utils.HttpUtils;
import top.allone.app.rfid_demo.utils.baseutils.CommoUtil;
import top.allone.app.rfid_demo.utils.baseutils.ToastUtils;
import top.allone.app.rfid_demo.utils.tcp.MessageHandler;
import top.allone.app.rfid_demo.utils.upApp.AppUtils;
import top.allone.app.mylibrary.Config;
import top.allone.app.mylibrary.util.AndroidUtil;
import top.allone.app.mylibrary.util.JsonUtil;
import top.allone.app.mylibrary.util.LogUtil;
import top.allone.app.mylibrary.util.SpUtil;
import top.allone.app.mylibrary.util.http.HttpMode;
import top.allone.app.mylibrary.util.http.HttpSender;
import top.allone.app.mylibrary.util.http.callback.StringCallback;

public class ControlDActivity extends BaseActivity<ActivityControlDarBinding> {
    List<PortBean> portBeans;
    private PortBeanAdapter portBeanAdapter;
    private List<ModeBean> modeBeans;
    private ModeBeanAdapter modeBeanAdapter;
    private String connectedClientIp;
    private List<EpcBean> resultBeans;
    private ResultBeanAdapter resultBeanAdapter;


    private NettyClientService nettyService;
    private boolean isBound = false;

    private Disposable countdownDisposable;
    private Disposable updateDisposable;

    private ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName className, IBinder service) {
            NettyClientService.LocalBinder binder = (NettyClientService.LocalBinder) service;
            nettyService = binder.getService();
            isBound = true;

            // 设置消息处理器
            nettyService.setMessageHandler(messageHandler);
        }

        @Override
        public void onServiceDisconnected(ComponentName arg0) {
            isBound = false;
        }
    };
    private UserEntityManager userEntityManager;


    @Override
    public int setLayoutresourceid() {
        return R.layout.activity_control_dar;
    }

    @Override
    protected ActivityControlDarBinding inflateViewBinding(LayoutInflater inflater) {
        return ActivityControlDarBinding.inflate(inflater);
    }

    @Override
    protected void onResume() {
        super.onResume();

        startCountdown();

        // 确保EventBus已注册
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }

        // 每次Activity恢复时都尝试启动服务，确保服务在运行
        Intent serviceIntent = new Intent(this, NettyServerService.class);
        startService(serviceIntent);

        if (!isBound) {
            setIp();
        }

        getUpdateApp();


    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 确保EventBus已注销
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
        if (countdownDisposable != null && !countdownDisposable.isDisposed()) {
            countdownDisposable.dispose();
        }
        if (updateDisposable != null && !updateDisposable.isDisposed()) {
            updateDisposable.dispose();
        }
        // 不再在Activity销毁时停止服务，让服务在后台继续运行
        Intent serviceIntent = new Intent(this, NettyServerService.class);
        stopService(serviceIntent);

        // 解绑服务
        if (isBound) {
            unbindService(connection);
            isBound = false;
        }

    }


    @Override
    protected void onPause() {
        super.onPause();
        if (countdownDisposable != null && !countdownDisposable.isDisposed()) {
            countdownDisposable.dispose();
        }

        if (updateDisposable != null && !updateDisposable.isDisposed()) {
            updateDisposable.dispose();
        }

        if (StrUtil.isNotEmpty(connectedClientIp)) {
            stopPos(connectedClientIp);
        }


    }

    @Override
    public void init() {
        super.init();

        String t = SpUtil.get(Constants.TOKEN, "3882ef4989fce83f4fd4d395e37bc747e8b45e08ca83a67eee2eaa078724d03b");
        String u = SpUtil.get(Constants.BASE_URL, "https://bibanglobal.sa");

        updateToken(t, u);

        Intent intent = new Intent(this, NettyClientService.class);
        bindService(intent, connection, Context.BIND_AUTO_CREATE);
        // 确保EventBus已注册
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }

        setIp();

        startCountdown();
    }

    private void updateToken(String t, String u) {
        SpUtil.put(Constants.TOKEN, t);
        SpUtil.put(Constants.BASE_URL, u);
        String response = "{\"access_token\":\"" + t + "\",\"expire_in\":604800,\"client_id\":\"428a8310cd442757ae699df5d894f051\"}";
        SpUtil.put(Config.LOGIN_DATA, response);
    }

    private void startCountdown() {
        countdownDisposable = Observable.interval(5, TimeUnit.SECONDS)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        aLong -> {
                            try {
                                binding.tvUpdate.setText(userEntityManager.getAllUsersSync().size() + "");
                                setIp();

                                postUniApp();
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                            if (StrUtil.isNotEmpty(connectedClientIp))
                                startPos(connectedClientIp);

                            LogUtil.e("开始扫描");
                        },
                        throwable -> {
                            // 处理异常
                            Log.e("RxJava", "定时任务出错: " + throwable.getMessage());
                        }
                );

        updateDisposable = Observable.interval(500, TimeUnit.SECONDS)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        aLong -> {
                            LogUtil.e("开始扫描");

                            try {

                                userEntityManager.getAllUsersByStatus("0", new UserEntityManager.UserListCallback() {
                                    @Override
                                    public void onSuccess(List<UserEntity> users) {
                                        runOnUiThread(() -> {
                                            try {
                                                binding.tvUpdate.setText(users.size() + "");
                                            } catch (Exception e) {
                                                throw new RuntimeException(e);
                                            }
                                        });
                                        for (UserEntity userEntity : users) {
                                            try {
                                                Thread.sleep(500);
                                                posthistory(userEntity);
                                            } catch (InterruptedException e) {
                                                throw new RuntimeException(e);
                                            }

                                        }


                                    }

                                    @Override
                                    public void onError(Exception e) {

                                    }
                                });

                            } catch (Exception e) {
                                e.printStackTrace();
                            }


                        },
                        throwable -> {
                            // 处理异常
                            Log.e("RxJava", "定时任务出错: " + throwable.getMessage());
                        }
                );

    }

    private void postUniApp() {
        HttpSender.getInstance()
                .setUrl("http://192.168.189.209:8080/getMessage")
                .setHttpMode(HttpMode.GET)
                .setCallback(new StringCallback() {
                    @Override
                    public void onResponse(String response) {
                        super.onResponse(response);
                        LogUtil.e("获取的数据：" + response);


                    }

                    @Override
                    public void onError(Request request, Exception e) {
                        super.onError(request, e);
                        hideLoading();
                    }

                    @Override
                    public void onAfter() {
                        super.onAfter();
                        hideLoading();
                    }


                }).send();
    }

    private void posthistory(UserEntity userEntity) {

        PostCheckInBean postCheckInBean = new PostCheckInBean(userEntity.getSn(), userEntity.getAntennaPort(),
                userEntity.getEpcHex(), userEntity.getTimestamp(), AndroidUtil.getValue(userEntity.getQrCode(), ""), AndroidUtil.getValue(userEntity.getReMark(), ""));

        String url = SpUtil.get(Constants.BASE_URL, "https://bibanglobal.sa") + "/" + MyUrl.check_in;
        HttpSender.getInstance()
                .setUrl(url)
                .setObj(postCheckInBean)
                .setHttpMode(HttpMode.JSON)
                .setCallback(new StringCallback() {
                    @Override
                    public void onResponse(String response) {
                        super.onResponse(response);
                        LogUtil.e("获取的数据：" + response);

                        userEntityManager.getUserByEpc(userEntity.getEpcHex(), new UserEntityManager.UserCallback() {
                            @Override
                            public void onSuccess(UserEntity user) {
                                user.setStatus("1");
                                userEntityManager.insertOrUpdateUser(user, new UserEntityManager.UserOperationCallback<Long>() {
                                    @Override
                                    public void onSuccess(Long result) {
                                        LogUtil.e("上传并更新成功" + userEntity.getEpcHex());
                                    }

                                    @Override
                                    public void onError(Exception e) {

                                    }
                                });
                            }

                            @Override
                            public void onError(Exception e) {

                            }
                        });

                    }

                    @Override
                    public void onError(Request request, Exception e) {
                        super.onError(request, e);
                        hideLoading();
                    }

                    @Override
                    public void onAfter() {
                        super.onAfter();
                        hideLoading();
                    }


                }).send();
    }

    private MessageHandler messageHandler = new MessageHandler() {
        @Override
        public void onMessageReceived(String message) {
            // 处理接收到的消息
            runOnUiThread(() -> {
                // 更新UI
                Log.d("NettyClient", "Received: " + message);
            });
        }

        @Override
        public void onConnected() {
            runOnUiThread(() -> {
                // 更新UI状态
                Log.d("NettyClient", "Connected to server");
            });
        }

        @Override
        public void onDisconnected() {
            runOnUiThread(() -> {
                // 更新UI状态
                Log.d("NettyClient", "Disconnected from server");
            });
        }

        @Override
        public void onException(Throwable throwable) {
            runOnUiThread(() -> {
                // 处理异常
                Log.e("NettyClient", "Exception: " + throwable.getMessage());
            });
        }
    };

    private String sn;

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onNettyServerEvent(NettyServerEvent event) {
        switch (event.getEventType()) {
            case NettyServerEvent.SERVER_STARTED:
                // 服务器已启动
                AndroidUtil.toast(event.getMessage());
                break;
            case NettyServerEvent.SERVER_STOPPED:
                // 服务器已停止
                AndroidUtil.toast(event.getMessage());
                break;
            case NettyServerEvent.CLIENT_CONNECTED:
                // 客户端已连接
                connectedClientIp = event.getClientIp();
                // 延迟2秒后发送盘点请求
                binding.tvLocalIp.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        startPos(connectedClientIp);
//                        LogUtil.e("客户端已连接发送盘点: " + connectedClientIp);
                    }
                }, 1000); // 延迟2秒
//                AndroidUtil.toast("客户端连接: " + connectedClientIp);
                // 更新UI，显示连接的客户端
//                updateClientList(connectedClientIp, true);
                break;
            case NettyServerEvent.CLIENT_DISCONNECTED:
                // 客户端已断开
                String disconnectedClientIp = event.getClientIp();
//                AndroidUtil.toast("客户端断开: " + disconnectedClientIp);
                // 更新UI，移除断开的客户端
//                updateClientList(disconnectedClientIp, false);
                break;
            case NettyServerEvent.MESSAGE_RECEIVED:
                // 收到客户端消息
                String message = event.getMessage();
                String clientIp = event.getClientIp();
//                LogUtil.e("收到消息: " + message);
                if (StrUtil.isNotEmpty(message)) {
                    try {
                        // 验证消息是否包含有效的JSON格式
                        if (message.contains("data")) {
                            // 预处理消息，确保JSON格式正确
                            String processedMessage = preprocessJsonMessage(message);
                            DatasBean datasBean = JsonUtil.json2Bean(processedMessage, DatasBean.class);

                            if (datasBean != null && CollUtil.isNotEmpty(datasBean.getData())) {
                                sn = AndroidUtil.getValue(datasBean.getSn(), AndroidUtil.getAndroidID(this));
//                        LogUtil.e("收到消息: " + datasBean.getData().size() + "条数据");
//                                for (EpcBean epcBean : datasBean.getData()) {
//                                    LogUtil.e("端口" + epcBean.getAntennaPort() + "EPC: " + epcBean.getEpcHex() + "时间戳: " + epcBean.getTimestamp());
//                                }
                                datasBean.getData().stream().forEach(epcBean -> {
                                    epcBean.setTimestamp(DateUtil.current());
                                });
                                filterDatas(datasBean.getData());
                            }
                        }
                    } catch (Exception e) {
                        Log.e("ControlDActivity", "JSON解析错误: " + e.getMessage(), e);
                        Log.e("ControlDActivity", "错误消息内容: " + message);
                        // 可以选择显示错误提示或进行其他错误处理
                    }
                }

                // 在UI上显示消息
//                displayMessage(clientIp, message);
                break;
            case NettyServerEvent.EXCEPTION_OCCURRED:
                // 发生异常
                String errorMessage = event.getMessage();
                AndroidUtil.toast("服务器异常: " + errorMessage);
                // 处理异常
//                handleException(errorMessage);
                break;
        }
    }

    private String deleteEpc;

    private void filterDatas(List<EpcBean> data) {
        if (CollUtil.isEmpty(modeBeans)) return;
        if (CollUtil.isEmpty(data)) return;

        if (modeBeans.size() == 1) {
            for (ModeBean modeBean : modeBeans) {
                for (EpcBean epcBean : data) {
                    EpcBean bean = new EpcBean();
                    bean.setTimestamp(epcBean.getTimestamp());
                    bean.setEpcHex(epcBean.getEpcHex());
                    bean.setAntennaPort(epcBean.getAntennaPort());
                    bean.setSn(sn);

                    if (bean.getEpcHex() != null && bean.getEpcHex().length() == 24) {
                        if (bean.getEpcHex().matches("[0-9A-Fa-f]+")) {
                            try {
                                String qr = QrEpcConverter.epcHexToQr(bean.getEpcHex());
                                bean.setQrcode(qr);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                        }

                    }

                    bean.setReMark(modeBean.getName());


//                    if (isBound && nettyService.isConnected()) {
//                        nettyService.sendMessage(JsonUtil.toJson(bean));
//                        AndroidUtil.toast("发送成功");
//                    } else {
//                        setIp();
//                    }

                    updateDb(bean);


                    resultBeans.add(bean);
                    if (resultBeanAdapter != null) {
                        resultBeanAdapter.notifyDataSetChanged();
                    }
                }
            }
            return;
        }

        for (EpcBean epcBean : data) {
            for (ModeBean modeBean : modeBeans) {
                // 确保portBeans不为null
                if (modeBean.getPortBeans() == null) {
                    continue;
                }

                boolean isPort = modeBean.getPortBeans().stream().anyMatch(portBean -> portBean.getPortCode() == epcBean.getAntennaPort());


                if (isPort) {
                    List<EpcBean> epcBeans = modeBean.getEpcBeans();
                    if (CollUtil.isEmpty(epcBeans)) {
                        epcBeans = new ArrayList<>();
                    }
                    boolean isExist = !CollUtil.isEmpty(epcBeans) && epcBeans.stream().anyMatch(epc -> epc != null && epcBean != null &&
                            epc.getEpcHex() != null && epcBean.getEpcHex() != null &&
                            epc.getEpcHex().equals(epcBean.getEpcHex()));

                    if (isExist) {
                        for (EpcBean epc : epcBeans) {
                            if (epc != null && epcBean != null &&
                                    epc.getEpcHex() != null && epcBean.getEpcHex() != null &&
                                    epc.getEpcHex().equals(epcBean.getEpcHex())) {
                                epc.setTimestamp(epcBean.getTimestamp());
                            }
                        }
                    } else {
                        epcBeans.add(epcBean);
                    }
                    modeBean.setEpcBeans(epcBeans);
                }
            }
        }


        modeBeans.stream().forEach(modeBean -> {
            modeBean.getEpcBeans().stream().forEach(epcBean -> {
                LogUtil.e("名字: " + modeBean.getName() + "  时间戳: " + epcBean.getTimestamp());
            });

        });


        for (int i = 0; i < modeBeans.size(); i++) {
            if (i + 1 < modeBeans.size()) {
                // 确保两个modeBean的epcBeans都不为null
                if (modeBeans.get(i) == null || modeBeans.get(i + 1) == null ||
                        modeBeans.get(i).getEpcBeans() == null || modeBeans.get(i + 1).getEpcBeans() == null) {
                    continue;
                }

                final int index = i;
                List<EpcBean> firstEpcBeans = modeBeans.get(index).getEpcBeans();
                List<EpcBean> secondEpcBeans = modeBeans.get(index + 1).getEpcBeans();

                if (CollUtil.isEmpty(firstEpcBeans) || CollUtil.isEmpty(secondEpcBeans)) {
                    continue;
                }

                for (EpcBean epcBean : firstEpcBeans) {
                    if (epcBean == null || epcBean.getEpcHex() == null) {
                        continue;
                    }

                    for (EpcBean epcBean1 : secondEpcBeans) {
                        if (epcBean1 == null || epcBean1.getEpcHex() == null) {
                            continue;
                        }

                        if (epcBean.getEpcHex().equals(epcBean1.getEpcHex())) {
                            EpcBean bean = new EpcBean();
                            bean.setTimestamp(epcBean.getTimestamp() > epcBean1.getTimestamp() ? epcBean.getTimestamp() : epcBean1.getTimestamp());
                            bean.setEpcHex(epcBean.getEpcHex());

                            if (bean.getEpcHex() != null && bean.getEpcHex().length() == 24) {
                                if (bean.getEpcHex().matches("[0-9A-Fa-f]+")) {

                                    try {
                                        String qr = QrEpcConverter.epcHexToQr(bean.getEpcHex());
                                        bean.setQrcode(qr);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }

                                }

                            }

                            String firstName = modeBeans.get(index).getName();
                            String secondName = modeBeans.get(index + 1).getName();
                            firstName = firstName != null ? firstName : "";
                            secondName = secondName != null ? secondName : "";

                            bean.setReMark(epcBean.getTimestamp() > epcBean1.getTimestamp() ?
                                    firstName : secondName);

//                            if (isBound && nettyService.isConnected()) {
//                                nettyService.sendMessage(JsonUtil.toJson(bean));
//                                AndroidUtil.toast("发送成功");
//                            }

                            updateDb(bean);
                            resultBeans.add(bean);
                            if (resultBeanAdapter != null) {
                                resultBeanAdapter.notifyDataSetChanged();
                            }
                            deleteEpc = epcBean.getEpcHex();
                        }
                    }
                }
            }
        }

        if (StrUtil.isNotEmpty(deleteEpc)) {
            for (ModeBean modeBean : modeBeans) {
                // 确保epcBeans不为null
                if (modeBean == null || modeBean.getEpcBeans() == null) {
                    continue;
                }

                int p = -1;
                List<EpcBean> epcBeans = modeBean.getEpcBeans();
                for (int i = 0; i < epcBeans.size(); i++) {
                    EpcBean epcBean = epcBeans.get(i);
                    if (epcBean != null && epcBean.getEpcHex() != null && epcBean.getEpcHex().equals(deleteEpc)) {
                        p = i;
                    }
                }
                if (p > -1 && p < epcBeans.size()) {
                    epcBeans.remove(p);
                }
            }
            deleteEpc = "";
        }

    }

    private void updateDb(EpcBean bean) {
        if (StrUtil.isEmpty(bean.getEpcHex())) return;
        UserEntity userEntity = new UserEntity();
        userEntity.setSn(AndroidUtil.getAndroidID(this));
        userEntity.setEpcHex(bean.getEpcHex());
        userEntity.setQrCode(AndroidUtil.getValue(bean.getQrcode(), ""));
        userEntity.setReMark(bean.getReMark());
        userEntity.setAntennaPort(bean.getAntennaPort() + "");
        userEntity.setTimestamp(bean.getTimestamp() + "");
        userEntity.setStatus("0");

        LogUtil.e("发送数据: " + JsonUtil.toJson(bean));

        userEntityManager.getUserByEpc(bean.getEpcHex(), new UserEntityManager.UserCallback() {
            @Override
            public void onSuccess(UserEntity user) {
                if (user != null) {
                    user.setQrCode(AndroidUtil.getValue(bean.getQrcode(), ""));
                    user.setTimestamp(bean.getTimestamp() + "");
                    user.setAntennaPort(bean.getAntennaPort() + "");
                    userEntityManager.updateUser(user, new UserEntityManager.UserOperationCallback<Integer>() {
                        @Override
                        public void onSuccess(Integer result) {
                            postEpcBean(bean);
                            LogUtil.e("更新成功" + bean.getEpcHex());
                        }

                        @Override
                        public void onError(Exception e) {

                        }
                    });
                } else {
                    userEntityManager.insertUser(userEntity, new UserEntityManager.UserOperationCallback<Long>() {
                        @Override
                        public void onSuccess(Long result) {
                            LogUtil.e("插入成功" + bean.getEpcHex());
                            postEpcBean(bean);
                        }

                        @Override
                        public void onError(Exception e) {

                        }
                    });
                }

            }

            @Override
            public void onError(Exception e) {

            }
        });

    }

    private void postEpcBean(EpcBean bean) {
        PostCheckInBean postCheckInBean = new PostCheckInBean(bean.getSn(), bean.getAntennaPort() + "",
                bean.getEpcHex(), bean.getTimestamp() + "", AndroidUtil.getValue(bean.getQrcode(), ""), AndroidUtil.getValue(bean.getReMark(), ""));

        String url = SpUtil.get(Constants.BASE_URL, "https://bibanglobal.sa") + "/" + MyUrl.check_in;
        HttpSender.getInstance()
                .setUrl(url)
                .setObj(postCheckInBean)
                .setHttpMode(HttpMode.JSON)
                .setCallback(new StringCallback() {
                    @Override
                    public void onResponse(String response) {
                        super.onResponse(response);
                        LogUtil.e("获取的数据：" + response);

                        userEntityManager.getUserByEpc(bean.getEpcHex(), new UserEntityManager.UserCallback() {
                            @Override
                            public void onSuccess(UserEntity user) {
                                user.setStatus("1");
                                userEntityManager.insertOrUpdateUser(user, new UserEntityManager.UserOperationCallback<Long>() {
                                    @Override
                                    public void onSuccess(Long result) {
                                        LogUtil.e("上传并更新成功" + bean.getEpcHex());
                                    }

                                    @Override
                                    public void onError(Exception e) {

                                    }
                                });
                            }

                            @Override
                            public void onError(Exception e) {

                            }
                        });

                    }

                    @Override
                    public void onError(Request request, Exception e) {
                        super.onError(request, e);
                        hideLoading();
                    }

                    @Override
                    public void onAfter() {
                        super.onAfter();
                        hideLoading();
                    }


                }).send();

    }


    @Override
    public void initData() {
        super.initData();

        userEntityManager = UserEntityManager.getInstance(this);
        // 启动服务（如果尚未运行）
//        Intent serviceIntent = new Intent(this, NettyServerService.class);
//        startService(serviceIntent);

        if (StrUtil.isNotEmpty(SpUtil.get("port", ""))) {
            portBeans = JsonUtil.json2List(SpUtil.get("port", ""), PortBean.class);
        } else {
            portBeans = new ArrayList<>();
            portBeans.add(new PortBean("端口一", 1));
            portBeans.add(new PortBean("端口二", 2));
            portBeans.add(new PortBean("端口三", 3));
            portBeans.add(new PortBean("端口四", 4));
        }


        binding.setPort.ryNames.setLayoutManager(new LinearLayoutManager(this));
        portBeanAdapter = new PortBeanAdapter(R.layout.item_port_bean, portBeans);
        binding.setPort.ryNames.setAdapter(portBeanAdapter);

        if (StrUtil.isNotEmpty(SpUtil.get("mode", ""))) {
            modeBeans = JsonUtil.json2List(SpUtil.get("mode", ""), ModeBean.class);
        } else {
            modeBeans = new ArrayList<>();
        }

        LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        binding.rySet.setLayoutManager(layoutManager);
        binding.rySet.setAdapter(modeBeanAdapter = new ModeBeanAdapter(R.layout.item_mode_bean, modeBeans));

        modeBeanAdapter.setOnItemClickListener(new OnItemClickListener() {
            @Override
            public void onItemClick(@NonNull BaseQuickAdapter<?, ?> adapter, @NonNull View view, int position) {

            }
        });

        resultBeans = new ArrayList<>();
        binding.ryRecords.setLayoutManager(new LinearLayoutManager(this));
        binding.ryRecords.setAdapter(resultBeanAdapter = new ResultBeanAdapter(R.layout.item_result_bean, resultBeans));

    }

    @Override
    public void initListener() {
        super.initListener();
        binding.imAdd.setOnClickListener(v -> {
            binding.setPort.getRoot().setVisibility(View.VISIBLE);
        });

        binding.setPort.show.setOnClickListener(v -> {
            binding.setPort.getRoot().setVisibility(View.GONE);
        });

        binding.setPort.llC.setOnClickListener(v -> {
        });

        binding.tvT.setOnClickListener(v -> {
//            startPos(connectedClientIp);

        });
        binding.tvUpdate.setOnClickListener(v -> {
            openActivity(UpdateActivity.class);
        });

        binding.setPort.tvSure.setOnClickListener(v -> {
            String name = binding.setPort.setName.getText().toString();
            if (StrUtil.isEmpty(name)) {
                AndroidUtil.toast("请输入名称");
                return;
            }

            List<PortBean> beans = portBeans.stream().filter(portBean -> portBean.getStatus() == 1).collect(Collectors.toList());

            if (CollUtil.isEmpty(beans)) {
                AndroidUtil.toast("请选择端口");
                return;
            }


            for (PortBean bean : portBeans) {
                if (bean.getStatus() == 1) {
                    bean.setStatus(3);
                    bean.setRemark(name);
                }
            }
            SpUtil.put("port", JsonUtil.toJson(portBeans));
            portBeanAdapter.notifyDataSetChanged();


            ModeBean modeBean = new ModeBean(name);
            modeBean.setPortBeans(beans);
            modeBeans.add(modeBean);
            modeBeanAdapter.notifyDataSetChanged();
            SpUtil.put("mode", JsonUtil.toJson(modeBeans));
            binding.setPort.getRoot().setVisibility(View.GONE);
            AndroidUtil.toast("添加成功");
            LogUtil.e("mode==" + JsonUtil.toJson(modeBeans));
        });

        // 添加测试按钮，用于向客户端发送消息
        binding.tvLocalIp.setOnClickListener(v -> {
            // 这里可以添加测试逻辑，例如向所有连接的客户端发送消息
            AndroidUtil.toast("测试服务器功能");
        });

        binding.btSave.setOnClickListener(v -> {
            String ip = binding.etIp.getText().toString();
            String port = binding.etPort.getText().toString();
            if (StrUtil.isNotEmpty(ip) && ip.startsWith("http")) {
                SpUtil.put(Constants.BASE_URL, ip);
                SpUtil.put(Constants.TOKEN, port);
                updateToken(ip, port);
            } else {
                SpUtil.put("set_ip", ip);
                SpUtil.put("set_port", port);
            }


            binding.llSet.setVisibility(View.GONE);
            setIp();
        });

        binding.tvSet.setOnClickListener(v -> {
            showSetview();
        });

        binding.page.setOnClickListener(v -> {
            if (binding.llSet.getVisibility() == View.VISIBLE) {
                binding.llSet.setVisibility(View.GONE);
            }
        });
    }

    private int page = 1;

//    private void getUpdateData() {
//        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
//        String formattedDate = formatter.format(Calendar.getInstance().getTime());
//
//        showLoading("正在拉取数据......", true);
//        Map<String, String> map = new HashMap<>();
//        map.put("per_page", "10");
//        map.put("page", page + "");
//        map.put("last_updated_at", formattedDate);
//        String url = SpUtil.get(Constants.BASE_URL, "https://bibanglobal.sa") + "/" + MyUrl.getFixedRfidList;
//        HttpSender.getInstance()
//                .setUrl(url)
//                .setObj(map)
//                .setHttpMode(HttpMode.GET)
//                .setCallback(new StringCallback() {
//                    @Override
//                    public void onResponse(String response) {
//                        super.onResponse(response);
//                        LogUtil.e("获取的数据：" + response);
//                        if (StrUtil.isEmpty(response)) return;
//
//                        UpdateDatas updateDatas = JsonUtil.json2Bean(response, UpdateDatas.class);
//                        if (CollUtil.isNotEmpty(updateDatas.getParticipants())) {
//                            updataUserTodb(updateDatas.getParticipants());
//                        }
//
//                        if (ObjUtil.isNotEmpty(updateDatas.getPaginate())) {
//                            if (page <= updateDatas.getPaginate().getTotal()) {
//                                page++;
//                                getUpdateData();
//                            }
//                        }
//
//
//                    }
//
//                    @Override
//                    public void onError(Request request, Exception e) {
//                        super.onError(request, e);
//                        hideLoading();
//                    }
//
//                    @Override
//                    public void onAfter() {
//                        super.onAfter();
//                        hideLoading();
//                    }
//
//
//                }).send();
//
//    }
//
//    private void updataUserTodb(List<UserEntity> participants) {
//        for (UserEntity userEntity : participants) {
//            if (StrUtil.isEmpty(userEntity.getQrCode())) return;
//            UserEntity user = new UserEntity();
//            user.setName(userEntity.getName());
//            user.setEmail(userEntity.getEmail());
//            user.setPhone(userEntity.getPhone());
//            user.setAvatar(userEntity.getAvatar());
//            user.setQrCode(userEntity.getQrCode());
//            user.setParticipantCategory(userEntity.getParticipantCategory());
//            user.setStatus(userEntity.getStatus());
//            user.updateTimestamp();
//            userEntityManager.getUserByQrcode(userEntity.getQrCode(), new UserEntityManager.UserCallback() {
//                @Override
//                public void onSuccess(UserEntity user) {
//                    if (ObjUtil.isEmpty(user)) {
//                        userEntityManager.insertOrUpdateUser(user, new UserEntityManager.UserOperationCallback<Long>() {
//                            @Override
//                            public void onSuccess(Long result) {
//                                LogUtil.e("添加成功：" + result);
//                            }
//
//                            @Override
//                            public void onError(Exception e) {
//
//                            }
//                        });
//                    }
//                }
//
//                @Override
//                public void onError(Exception e) {
//
//                }
//            });
//
//        }
//    }


    private void setIp() {
        String localIP = CommoUtil.getIPAddress(this);
        String remoteIP = SpUtil.get("set_ip", "");
        String remotePort = SpUtil.get("set_port", "");

        String datas = "LocalIP：" + localIP + "\n" + "set_ip:" + remoteIP + "\n" + "set_port:" + remotePort;
        LogUtil.e(datas);
        binding.tvLocalIp.setText(datas);

//        if (StrUtil.isNotEmpty(remoteIP)) {
////            // 启动服务并传递连接参数
//            Intent serviceIntent = new Intent(this, NettyClientService.class);
//            serviceIntent.putExtra("host", remoteIP);  // 服务器IP
//            serviceIntent.putExtra("port", remotePort != null ? Integer.parseInt(remotePort) : 8080);             // 服务器端口
//            startService(serviceIntent);
//        }
    }

    private void showSetview() {

        binding.llSet.setVisibility(View.VISIBLE);
    }

    private void getUpdateApp() {
        showLoading(R.string.loading);
        String url = MyUrl.versionUrl + Constants.projectCode + "/" + AppUtils.getVersionCode(this);
        HttpSender.getInstance()
                .setUrl(url)
                .setHttpMode(HttpMode.GET)
                .setCallback(new StringCallback() {
                    @Override
                    public void onResponse(String response) {
                        super.onResponse(response);
                        LogUtil.e("获取的数据：" + response);
                        if (StrUtil.isBlank(response)) {
//                            ToastUtils.showToast(getString(R.string.is_latest_version));
                            return;
                        }
                        VersionBean versionBean = JsonUtil.json2Bean(response, VersionBean.class);
                        if (ObjUtil.isNotEmpty(versionBean) && versionBean.getVersionNum() > AppUtils.getVersionCode(ControlDActivity.this)) {
                            UpdateVersionShowDialog.show(ControlDActivity.this, versionBean);
                        } else {
                            ToastUtils.showToast(getString(R.string.is_latest_version));
                        }

                    }

                    @Override
                    public void onAfter() {
                        super.onAfter();
                        hideLoading();
                        LogUtil.e("获取的数据：" + "onAfter");
                    }


                }).send();
    }


    /**
     * 开始扫码
     */
    public void startPos(String url) {

        String param = "{\"type\":\"Reader-startInventoryRequest\",\"backgroundInventory\":\"true\",\"tagFilter\":{\"tagMemoryBank\":\"epc\",\"bitOffset\":0,\"bitLength\":0,\"hexMask\":null}}";

        PostStartBean postStartBean = JsonUtil.json2Bean(param, PostStartBean.class);
        HttpSender.getInstance()
                .setUrl("http://" + url + ":" + "8080" + "/InventoryController/startInventoryRequest")
                .setObj(postStartBean)
                .setHttpMode(HttpMode.JSON)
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
//

    /**
     * 结束扫码
     */
    public void stopPos(String url) {
        String param = "{\"type\":\"Reader-stopInventoryRequest\"}";
        PostStopBean postStopBean = JsonUtil.json2Bean(param, PostStopBean.class);
        HttpSender.getInstance()
                .setUrl("http://" + url + ":" + "8080" + "/InventoryController/stopInventoryRequest")
                .setObj(postStopBean)
                .setHttpMode(HttpMode.JSON)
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

    // 添加预处理JSON消息的方法
    private String preprocessJsonMessage(String message) {
        if (StrUtil.isEmpty(message)) {
            return "{}";
        }

        try {
            // 尝试解析原始消息以检查是否已经是有效的JSON
            JSON.parseObject(message);
            // 如果没有异常，说明已经是有效的JSON
            return message;
        } catch (Exception e) {
            // 如果解析失败，尝试修复
            Log.w("ControlDActivity", "原始消息解析失败，尝试修复: " + e.getMessage());
            Log.w("ControlDActivity", "原始消息内容: " + message);
        }

        // 修复常见的JSON格式问题
        String processed = message;

        // 修复转义字符
        processed = processed.replace("\\", "\\\\")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");

        // 修复特定的JSON格式错误（根据日志中的错误信息）
        // 修复类似 "tidHex":"E2801"}}] 这样的错误
        processed = processed.replaceAll("\"tidHex\":\"([^\"]*)\"}\\s*}\\s*\\]", "\"tidHex\":\"$1\"}}]");

        // 确保引号正确闭合
        int quoteCount = 0;
        for (char c : processed.toCharArray()) {
            if (c == '"') {
                quoteCount++;
            }
        }

        // 如果引号数量为奇数，尝试添加一个引号
        if (quoteCount % 2 == 1) {
            processed = processed + "\"";
        }

        // 确保大括号正确闭合
        int openBraces = 0;
        int closeBraces = 0;
        for (char c : processed.toCharArray()) {
            if (c == '{') openBraces++;
            if (c == '}') closeBraces++;
        }

        if (openBraces > closeBraces) {
            for (int i = 0; i < openBraces - closeBraces; i++) {
                processed = processed + "}";
            }
        }

        // 确保方括号正确闭合
        int openBrackets = 0;
        int closeBrackets = 0;
        for (char c : processed.toCharArray()) {
            if (c == '[') openBrackets++;
            if (c == ']') closeBrackets++;
        }

        if (openBrackets > closeBrackets) {
            for (int i = 0; i < openBrackets - closeBrackets; i++) {
                processed = processed + "]";
            }
        }

        Log.d("ControlDActivity", "修复后的消息: " + processed);
        return processed;
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        // 处理新的intent数据
        Log.d("ControlDActivity", "Received new intent");
        // 设置新的intent为当前intent
        setIntent(intent);

        // 如果有需要处理的特定数据，可以在这里添加
        // 例如：处理从通知或其他应用传递过来的数据
    }
}
