package top.allone.app.rfid_demo.service;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.util.Log;

import top.allone.app.rfid_demo.utils.tcp.MessageHandler;
import top.allone.app.rfid_demo.utils.tcp.NettyTcpClient;
import top.allone.app.mylibrary.util.LogUtil;
import top.allone.app.mylibrary.util.SpUtil;

public class NettyClientService extends Service {
    private NettyTcpClient client;
    private String host;
    private int port;
    private boolean isConnected = false;
    private final IBinder binder = new LocalBinder();

    // 回调接口，用于向Activity传递消息
    private MessageHandler messageHandler;

    public class LocalBinder extends Binder {
        public NettyClientService getService() {
            return NettyClientService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        LogUtil.e("NettyClientService onCreate");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        LogUtil.e("NettyClientService onStartCommand");

        // 获取传递的参数
        if (intent != null) {
            host = intent.getStringExtra("host");
            port = intent.getIntExtra("port", 8082);

            // 处理可能为null的情况
            if (host == null || host.isEmpty()) {
                host = "127.0.0.1";
            }

            LogUtil.e("当前ip=" + host + ":" + port);

            // 如果已有连接，先断开
            if (isConnected) {
                disconnect();
            }

            // 启动客户端连接
            connect();
        }

        return START_STICKY; // 服务被杀死后会自动重启
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        disconnect();
        LogUtil.e("NettyClientService onDestroy");
    }

    /**
     * 设置消息处理器
     *
     * @param handler 消息处理器
     */
    public void setMessageHandler(MessageHandler handler) {
        this.messageHandler = handler;
    }

    /**
     * 连接到服务器
     */
    private void connect() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    // 添加host和port的有效性检查
                    if (host == null || host.isEmpty()) {
                        LogUtil.e("主机地址无效");
                        return;
                    }

                    if (port <= 0 || port > 65535) {
                        LogUtil.e("端口号无效: " + port);
                        return;
                    }

                    client = new NettyTcpClient(host, port);

                    // 设置消息处理器
                    client.setMessageHandler(new MessageHandler() {
                        @Override
                        public void onMessageReceived(String message) {
                            LogUtil.e("收到服务端消息: " + message);
                            if (messageHandler != null) {
                                messageHandler.onMessageReceived(message);
                            }
                        }

                        @Override
                        public void onConnected() {
                            isConnected = true;
                            LogUtil.e("连接到服务器成功");
                            if (messageHandler != null) {
                                messageHandler.onConnected();
                            }
                        }

                        @Override
                        public void onDisconnected() {
                            isConnected = false;
                            LogUtil.e("与服务器断开连接");
                            if (messageHandler != null) {
                                messageHandler.onDisconnected();
                            }
                        }

                        @Override
                        public void onException(Throwable throwable) {
                            isConnected = false;
                            LogUtil.e("客户端发生异常: " + throwable.getMessage());
                            if (messageHandler != null) {
                                messageHandler.onException(throwable);
                            }
                        }
                    });

                    LogUtil.e("连接到服务器: " + host + ":" + port);
                    client.connect();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                    LogUtil.e("连接服务器异常: " + e.getMessage());
                    isConnected = false;
                } catch (Exception e) {
                    e.printStackTrace();
                    LogUtil.e("连接服务器失败: " + e.getMessage());
                    isConnected = false;
                }
            }
        }).start();
    }

    /**
     * 发送消息到服务器
     *
     * @param message 消息内容
     */
    public void sendMessage(String message) {
        if (client != null && isConnected) {
            new Thread(() -> client.sendMessage(message)).start();
        } else {
            LogUtil.e("客户端未连接，无法发送消息");
        }
    }

    /**
     * 断开与服务器的连接
     */
    public void disconnect() {
        if (client != null) {
            new Thread(() -> {
                client.disconnect();
                isConnected = false;
            }).start();
        }
    }

    /**
     * 检查客户端是否已连接
     *
     * @return 是否已连接
     */
    public boolean isConnected() {
        return isConnected;
    }
}