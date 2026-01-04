package top.allone.app.rfid_demo.common;

public final class Constants {
    public static final String bugglyId = "9c0f0c5c5c5c5c5c5c5c5c5c5c5c5c5c";

    /**
     * event消息状态值
     */
    public static final int EVENT_STATUS_ERROR = -1;
    public static final int EVENT_STATUS_SUCCESS = 0;

    public static final int YBX = 1;//优博讯
    public static final int CW = 2;//成为
    public static final int Dj = 3;//东集
    public static final int BLE = 4;//蓝牙

    public static final String[] DEVICE_NAMES = {"", "优博讯", "成为", "东集"};

    public static final String PREF_LAN = "lan";

    public static final String WEB = "web";

    public static final String MERCHANT_INFO = "merchant_info";
    public static final String MERCHANT_ID = "merchant_id";

    public static final String SCHOOL_ID = "school_id";
    public static final String USER_NAME = "user_name";

    public static String projectCode = "BiBan-Reader";
    public static String TOKEN = "rfid_token";
    public static String BASE_URL = "rfid_base_url";
}