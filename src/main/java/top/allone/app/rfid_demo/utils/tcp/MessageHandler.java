package top.allone.app.rfid_demo.utils.tcp;

public interface MessageHandler {
    void onMessageReceived(String message);

    void onConnected();

    void onDisconnected();

    void onException(Throwable throwable);
}
