package top.allone.app.rfid_demo.utils.tcp;

import io.netty.channel.Channel;

public interface ServerMessageHandler {
    void onMessageReceived(Channel channel, String message);

    void onClientConnected(Channel channel);

    void onClientDisconnected(Channel channel);

    void onException(Channel channel, Throwable throwable);
}
