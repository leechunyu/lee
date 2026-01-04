package top.allone.app.rfid_demo.service;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

import org.greenrobot.eventbus.EventBus;

import io.netty.channel.Channel;
import top.allone.app.rfid_demo.event.NettyServerEvent;
import top.allone.app.rfid_demo.utils.tcp.NettyTcpServer;
import top.allone.app.rfid_demo.utils.tcp.ServerMessageHandler;
import top.allone.app.mylibrary.util.LogUtil;

public class NettyServerService extends Service {
    private NettyTcpServer server;
    private static final int SERVER_PORT = 8081;
    private boolean isServerRunning = false;
    private static final int RESTART_DELAY = 3000; // 3秒后重启

    @Override
    public void onCreate() {
        super.onCreate();
        LogUtil.e("NettyServerService onCreate");
        startNettyServer();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        LogUtil.e("NettyServerService onStartCommand");

        // 如果服务器没有运行，则尝试启动它
        if (!isServerRunning) {
            startNettyServer();
        }

        // 确保服务被杀死后会自动重启
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null; // 不提供绑定服务
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        isServerRunning = false;
        stopNettyServer();
        // 发送服务停止事件
        EventBus.getDefault().post(new NettyServerEvent(NettyServerEvent.SERVER_STOPPED, "服务器已停止"));
        LogUtil.e("NettyServerService onDestroy");
    }

    private void startNettyServer() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    isServerRunning = true;

                    // 如果之前已经有服务器实例，先停止它
                    if (server != null) {
                        server.stop();
                    }

                    server = new NettyTcpServer(SERVER_PORT);

                    // 设置消息处理器
                    server.setMessageHandler(new ServerMessageHandler() {
                        @Override
                        public void onMessageReceived(Channel channel, String message) {
//                            LogUtil.e("收到客户端消息: " + message);
                            // 获取客户端IP
                            String clientIp = channel.remoteAddress().toString().substring(1).split(":")[0];
//                            LogUtil.e("客户端IP: " + clientIp + ", 消息内容: " + message);
                            // 发送消息接收事件
                            EventBus.getDefault().post(new NettyServerEvent(
                                    NettyServerEvent.MESSAGE_RECEIVED, message, clientIp, channel));
                        }

                        @Override
                        public void onClientConnected(Channel channel) {
                            // 获取客户端IP
                            String clientIp = channel.remoteAddress().toString().substring(1).split(":")[0];
                            LogUtil.e("客户端已连接: " + channel.remoteAddress());
                            LogUtil.e("连接的客户端IP: " + clientIp);
                            // 发送客户端连接事件
                            EventBus.getDefault().post(new NettyServerEvent(
                                    NettyServerEvent.CLIENT_CONNECTED, "客户端已连接", clientIp, channel));
                        }

                        @Override
                        public void onClientDisconnected(Channel channel) {
                            // 获取客户端IP
                            String clientIp = channel.remoteAddress().toString().substring(1).split(":")[0];
                            LogUtil.e("客户端已断开: " + channel.remoteAddress());
                            LogUtil.e("断开的客户端IP: " + clientIp);
                            // 发送客户端断开事件
                            EventBus.getDefault().post(new NettyServerEvent(
                                    NettyServerEvent.CLIENT_DISCONNECTED, "客户端已断开", clientIp, channel));
                        }

                        @Override
                        public void onException(Channel channel, Throwable throwable) {
                            // 获取客户端IP（如果channel不为null）
                            String clientIp = "未知";
                            if (channel != null) {
                                clientIp = channel.remoteAddress().toString().substring(1).split(":")[0];
                            }
                            LogUtil.e("客户端发生异常: " + throwable.getMessage());
                            LogUtil.e("异常客户端IP: " + clientIp);
                            // 发送异常事件
                            EventBus.getDefault().post(new NettyServerEvent(
                                    NettyServerEvent.EXCEPTION_OCCURRED, throwable.getMessage(), clientIp, throwable));
                        }
                    });

                    LogUtil.e("启动Netty服务端");
                    // 发送服务器启动事件
                    EventBus.getDefault().post(new NettyServerEvent(NettyServerEvent.SERVER_STARTED, "服务器已启动，监听端口: " + SERVER_PORT));
                    LogUtil.e("Netty服务器已在端口 " + SERVER_PORT + " 上启动");
                    server.start();
                } catch (InterruptedException e) {
                    isServerRunning = false;
                    e.printStackTrace();
                    LogUtil.e("启动Netty服务端异常: " + e.getMessage());
                    // 发送异常事件
                    EventBus.getDefault().post(new NettyServerEvent(
                            NettyServerEvent.EXCEPTION_OCCURRED, "启动服务器异常: " + e.getMessage()));

                    // 尝试重启服务器
                    restartServer();
                } catch (Exception e) {
                    isServerRunning = false;
                    e.printStackTrace();
                    LogUtil.e("Netty服务端发生未知异常: " + e.getMessage());
                    // 发送异常事件
                    EventBus.getDefault().post(new NettyServerEvent(
                            NettyServerEvent.EXCEPTION_OCCURRED, "服务器未知异常: " + e.getMessage()));

                    // 尝试重启服务器
                    restartServer();
                }
            }
        }).start();
    }

    private void restartServer() {
        LogUtil.e("尝试在 " + RESTART_DELAY + "ms 后重启服务器");
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                LogUtil.e("正在重启服务器...");
                startNettyServer();
            }
        }, RESTART_DELAY);
    }

    private void stopNettyServer() {
        isServerRunning = false;
        if (server != null) {
            server.stop();
            server = null;
        }
    }
}