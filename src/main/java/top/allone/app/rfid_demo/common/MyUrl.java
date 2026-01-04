package top.allone.app.rfid_demo.common;

public class MyUrl {

    //    public static String baseUrl = "https://shatespy.hikborei.net/api/";//收银
//    public static String baseUrl = "http://192.168.0.181:8080/";
//    public static String baseUrl = "http://teststxb.hikborei.net:38080/api/admin/";
    public static String baseUrl = "https://shatespy.hikborei.net/api/";//rfid固定读写器
    //登录
    public static String login = baseUrl + "/oauth2/token";//登录


    public static String versionUrl = "http://version.hikrfid.com/prod-api/project/version/api/";

    public static String handeldInfo = baseUrl + "/merchantApp/merchant/info";//获取商户信息
    public static String start = baseUrl + "shangpinyun/smartPos/startPos";
    public static String end = baseUrl + "shangpinyun/smartPos/stopPos";
    public static String startBack = baseUrl + "shangpinyun/smartPos/returnStartPos";
    public static String endBack = baseUrl + "shangpinyun/smartPos/returnStopPos";

    public static String startBbj = baseUrl + "shangpinyun/smartPos/callStartPos";
    public static String endBbj = baseUrl + "shangpinyun/smartPos/callStopPos";

    public static String getCallList = baseUrl + "shangpinyun/smartPos/getCallList";


    //固定式rfid


    public static String getFixedRfidList = "api/v2/participants-access/list";
    public static String check_in = "api/v2/participants-access/check-in";//签到签出


}
