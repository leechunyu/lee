package top.allone.app.rfid_demo.event;

import io.netty.channel.Channel;

/**
 * Netty服务器事件类，用于在服务和Activity之间传递消息
 */
public class NettyServerEvent {
    public static final int CLIENT_CONNECTED = 1;
    public static final int CLIENT_DISCONNECTED = 2;
    public static final int MESSAGE_RECEIVED = 3;
    public static final int SERVER_STARTED = 4;
    public static final int SERVER_STOPPED = 5;
    public static final int EXCEPTION_OCCURRED = 6;

    private int eventType;
    private String message;
    private String clientIp;
    private Object data;

    public NettyServerEvent(int eventType) {
        this.eventType = eventType;
    }

    public NettyServerEvent(int eventType, String message) {
        this.eventType = eventType;
        this.message = message;
    }

    public NettyServerEvent(int eventType, String message, String clientIp) {
        this.eventType = eventType;
        this.message = message;
        this.clientIp = clientIp;
    }

    public NettyServerEvent(int eventType, String message, String clientIp, Object data) {
        this.eventType = eventType;
        this.message = message;
        this.clientIp = clientIp;
        this.data = data;
    }

    public int getEventType() {
        return eventType;
    }

    public String getMessage() {
        return message;
    }

    public String getClientIp() {
        return clientIp;
    }

    public Object getData() {
        return data;
    }
}