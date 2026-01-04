package top.allone.app.rfid_demo.utils.baseutils;

import android.util.Log;

import com.rscja.deviceapi.RFIDWithUHFUART;
import com.rscja.deviceapi.entity.UHFTAGInfo;
import com.seuic.uhf.EPC;
import com.seuic.uhf.UHFService;
import com.ubx.usdk.RFIDSDKManager;
import com.ubx.usdk.listener.InitListener;
import com.ubx.usdk.rfid.RfidManager;

import org.greenrobot.eventbus.EventBus;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import top.allone.app.rfid_demo.MyApplication;
import top.allone.app.rfid_demo.bean.EventRfidBean;
import top.allone.app.rfid_demo.common.Constants;


/**
 * rfid操作类
 */
public class RfidUtil {

    private RFIDWithUHFUART mRfidCw;//成为
    private RfidManager mRfidYbx;//优博讯

    public UHFService mRfidDj;//东集

    private RfidCallback rfidCallback;


    private boolean isRfiding = false;//是否正在读取rfid


    private RfidUtil() {
        rfidCallback = new RfidCallback();
    }

    private static RfidUtil instance;

    public static RfidUtil getInstance() {
        synchronized (RfidUtil.class) {
            if (instance == null) {
                instance = new RfidUtil();
            }
        }
        return instance;
    }

    /**
     * rfid初始化之后就可以根据Myapplication.dev去判断对应的手持机了
     */
    public void initRfid() {
        if (initCw() || initYbx() || initYbx()) {
//            Logger.e("当前设备："+DEVICE_NAMES[MyApplication.dev]);
        }

    }

    /**
     * 初始化东大集成-东集
     *
     * @return
     */
    private boolean initDj() {
        try {
            //如果希望系统UHFrfid_demo服务退出，则使用带参数的getInstance接口。
            mRfidDj = UHFService.getInstance(MyApplication.context);
            if (mRfidDj != null) {
                MyApplication.dev = Constants.Dj;
                mRfidDj.open();
                mRfidDj.registerReadTags(rfidCallback);
                //设置附加参数TID
                byte[] embd = new byte[255];
                embd[0] = (byte) 2;//2TID，3USER
                embd[1] = (byte) 0;//起始地址
                embd[2] = (byte) 12;//数据长度
                //embd[3]//四个字节访问密码，默认无密码00000000
                mRfidDj.setParamBytes(UHFService.PARAMETER_TAG_EMBEDEDDATA, embd);
                return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 初始化成为
     *
     * @return 是否初始化成功
     */
    private boolean initCw() {
        try {
            mRfidCw = RFIDWithUHFUART.getInstance();
            if (mRfidCw == null) {
                return false;
            }
            mRfidCw.init();
            mRfidCw.setEPCAndTIDMode();
            mRfidCw.setInventoryCallback(rfidCallback);
            MyApplication.dev = Constants.CW;
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 初始化优博讯
     *
     * @return 是否初始化成功
     */
    private boolean initYbx() {
        final boolean[] wait = {true};
        final boolean[] isSuccess = {false};
        try {
            // 在异步回调中拿到RFID实例
            RFIDSDKManager.getInstance().init(new InitListener() {
                @Override
                public void onStatus(boolean status) {
                    if (status) {
                        //初始化成功
                        mRfidYbx = RFIDSDKManager.getInstance().getRfidManager();
                        mRfidYbx.registerCallback(rfidCallback);
                        mRfidYbx.setQueryMode(1);
                        RFIDSDKManager.getInstance().enableScanHead(false);//长距设备，关闭手柄按钮控制扫描头出光（Long distance device, close the handle button to control the scanning head light）
                        MyApplication.dev = Constants.YBX;
                    } else {
                        //初始化失败
                    }
                    wait[0] = false;
                    isSuccess[0] = status;
                }
            });
        } catch (Exception e) {
            wait[0] = false;
            return false;
        }

        //死循环等待回调
        while (wait[0]) {

        }
        return isSuccess[0];
    }


    /**
     * 东集读取温度
     *
     * @param manufacturer （1：宜链，2：悦和，3：英诺尔，4：宜链2，5：宜链通断，6：Magnus）（U6）
     * @return
     */
    private double readTagTemperature(String epc, byte[] passWord, int manufacturer) {
        if (MyApplication.dev == Constants.Dj) {
            return mRfidDj.readTagTemperature(getHexByteArray(epc), passWord, manufacturer);
        }
        return -1;
    }

    private byte[] getHexByteArray(String hexString) {
        byte[] buffer = new byte[hexString.length() / 2];
        if (hexString == null || hexString.equals("")) {
            return null;
        }
        hexString = hexString.toUpperCase();
        int length = hexString.length() / 2;
        char[] hexChars = hexString.toCharArray();
        for (int i = 0; i < length; i++) {
            int pos = i * 2;
            buffer[i] = (byte) (charToByte(hexChars[pos]) << 4 | charToByte(hexChars[pos + 1]));
        }
        return buffer;
    }

    private byte charToByte(char c) {
        return (byte) "0123456789ABCDEF".indexOf(c);
    }


    /**
     * 开始批量扫描
     */
    public void startRfidBatchScanning() {
        if (MyApplication.dev == -1) {
            ToastUtils.showToast("设备未连接");
            return;
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                //开始识别
                switch (MyApplication.dev) {
                    case Constants.CW:
                        mRfidCw.startInventoryTag();
                        isRfiding = true;
                        break;
                    case Constants.YBX:
                        try {
                            mRfidYbx.startRead();
                            isRfiding = true;

                        } catch (Exception e) {

                        }
                        break;
                    case Constants.Dj:
                        Boolean ret1 = mRfidDj.inventoryStart();
                        isRfiding = true;
                        if (!ret1) {
                            Log.e("测试", "东集startBarcodeRfid: 开启失败");
                        }
                        break;
                    case Constants.BLE:
//                        BleUtil.getInstance().batchScanBle();
                        isRfiding = true;
                        break;
                }
            }
        }).start();
    }

    private void workEpc(String EPC, final String TID, final String strRSSI) {
        Log.e("测试rfid返回", "EPC: " + EPC + "TID: " + TID + "strRSSI: " + strRSSI);
        EventRfidBean eventRfidBean = new EventRfidBean();
        eventRfidBean.setCode(Constants.EVENT_STATUS_SUCCESS);
        eventRfidBean.setEpc(EPC);
        eventRfidBean.setRssi(strRSSI);
        eventRfidBean.setTid(TID);

        EventBus.getDefault().post(eventRfidBean);
    }

    /**
     * 开始单次扫描
     */
    public void startRfidSingleScanning() {
        if (MyApplication.dev == -1) {
            ToastUtils.showToast("设备未连接");
            return;
        }

        //开始识别
        switch (MyApplication.dev) {
            case Constants.CW:
                UHFTAGInfo uhftagInfo = mRfidCw.inventorySingleTag();
                if (ObjectUtil.isNotEmpty(uhftagInfo))
                    workEpc(StrUtil.isEmpty(uhftagInfo.getEPC()) ? "" : uhftagInfo.getEPC(), StrUtil.isEmpty(uhftagInfo.getTid()) ? "" : uhftagInfo.getTid(), StrUtil.isEmpty(uhftagInfo.getRssi()) ? "" : uhftagInfo.getRssi());
                break;
            case Constants.YBX:
                mRfidYbx.inventorySingle();
                break;
            case Constants.Dj:
                EPC epc = new EPC();
                Boolean ret1 = mRfidDj.inventoryOnce(epc, 200);
                if (!ret1) {
                    Log.e("测试", "东集startBarcodeRfid: 开启失败");
                } else {
                    workEpc(epc.getId(), epc.getEmbeded(), "-1");
                }
                break;
            case Constants.BLE:
//                BleUtil.getInstance().signScanBle();
                break;
        }
    }


    /**
     * 停止扫描
     */
    public void stopRfidScanning() {
        if (MyApplication.dev == -1) {
            ToastUtils.showToast("设备未连接");
            return;
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                //开始识别
                switch (MyApplication.dev) {
                    case Constants.CW:
                        mRfidCw.stopInventory();
                        isRfiding = false;
                        break;
                    case Constants.YBX:
                        try {
                            mRfidYbx.stopInventory();
                            isRfiding = false;
                        } catch (Exception e) {

                        }
                        break;
                    case Constants.Dj:
                        Boolean ret1 = mRfidDj.inventoryStop();
                        isRfiding = false;
                        if (!ret1) {
                            Log.e("测试", "东集startBarcodeRfid: 开启失败");
                        }
                        break;
                    case Constants.BLE:
//                        BleUtil.getInstance().stopScanBle();
                        isRfiding = false;
                        break;
                }
            }
        }).start();

    }

    /**
     * 设置功率
     */
    public void setRfidPower(int power) {
        if (MyApplication.dev == -1) {
            ToastUtils.showToast("设备未连接");
            return;
        }

        //开始识别
        switch (MyApplication.dev) {
            case Constants.CW:
                mRfidCw.setPower(power);
                break;
            case Constants.YBX:
                mRfidYbx.setOutputPower((byte) power);
                break;
            case Constants.Dj:
                Boolean ret1 = mRfidDj.setPower(power);
//                    if (ret1) {
//                        XToastUtils.toast("功率设置失败");
//                    }
                break;
            case Constants.BLE:
//                BleUtil.getInstance().setPower(power);
                break;
        }
    }


    /**
     * 写标签
     *
     * @param tid 目标标签的tid
     * @param pwd 写入密码
     * @param epc 写入的epc
     * @return
     */
    public boolean writeEpc(String tid, String pwd, String epc) {

        boolean isSuccess = false;
        //开始识别
        switch (MyApplication.dev) {
            case Constants.CW:
                isSuccess = mRfidCw.writeDataToEpc(pwd, epc);
                break;
            case Constants.YBX:

                isSuccess = mRfidYbx.writeTagEpcByTid(tid, pwd, epc) == 0;
                break;
            case Constants.Dj:
//                isSuccess = mRfidDj.writeTagDataEx();
                break;
            case Constants.BLE:
                //蓝牙写入暂时放着
//                        BleUtil.getInstance().write();

                break;
        }
        return isSuccess;
    }

    public boolean isRfiding() {
        return isRfiding;
    }

    public void setRfiding(boolean rfiding) {
        isRfiding = rfiding;
    }
}