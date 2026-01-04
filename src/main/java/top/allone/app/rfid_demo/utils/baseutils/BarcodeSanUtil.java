package top.allone.app.rfid_demo.utils.baseutils;


import static android.device.ScanManager.ACTION_DECODE;


import static top.allone.app.rfid_demo.common.Constants.DEVICE_NAMES;

import android.app.Activity;
import android.content.IntentFilter;
import android.device.ScanManager;
import android.device.scanner.configuration.PropertyID;

import androidx.core.content.ContextCompat;

import com.orhanobut.logger.Logger;
import com.rscja.barcode.BarcodeDecoder;
import com.rscja.barcode.BarcodeFactory;
import com.seuic.scanner.Scanner;
import com.seuic.scanner.ScannerFactory;

import java.util.Timer;
import java.util.TimerTask;


import top.allone.app.mylibrary.Config;
import top.allone.app.rfid_demo.MyApplication;
import top.allone.app.rfid_demo.common.Constants;


public class BarcodeSanUtil {

    private BarcodeDecoder scanCW;
    private BarcodeSanCallBack callBack;
    private ScanManager scanYBX;
    private Scanner scanDj;

    private Boolean isQrRead = false;


    private BarcodeSanUtil() {
        callBack = new BarcodeSanCallBack();
    }

    private static BarcodeSanUtil instance;

    public static BarcodeSanUtil getInstance() {
        synchronized (BarcodeSanUtil.class) {
            if (instance == null) {
                instance = new BarcodeSanUtil();
            }
        }
        return instance;
    }

    /**
     * 优博讯二维码初始化
     */
    private void initScan() {
        scanYBX = new ScanManager();
        boolean powerOn = scanYBX.getScannerState();
        if (!powerOn) {
            powerOn = scanYBX.openScanner();
        }
        scanYBX.switchOutputMode(0);//设置输出模式为Intent/广播模式
//        initBarcodeParameters();
    }


    /**
     * 东集成二维码初始化
     */
    private void initDj() {
        //东集二维码扫描只是初始化了，后面的还没写
        scanDj = ScannerFactory.getScanner(Config.app());
        scanDj.open();
        scanDj.setDecodeInfoCallBack(callBack);
    }

    /**
     * 二维码初始化
     */
    public void initBarcodeDecoder() {
        isQrRead = false;
        Logger.e("当前设备：" + DEVICE_NAMES[MyApplication.dev]);
        switch (MyApplication.dev) {
            case Constants.CW:
                //成为
                scanCW = BarcodeFactory.getInstance().getBarcodeDecoder();
                scanCW.open(MyApplication.context);
                scanCW.setDecodeCallback(callBack);
                break;
            case Constants.YBX:
                //优博讯
                initScan();
                break;
            case Constants.Dj:
                //东集
                initDj();
                break;
        }
    }


    public void registerReceiver(boolean register, Activity activity) {
        if (register && (MyApplication.dev == Constants.YBX || MyApplication.dev == -1)) {
            if (scanYBX == null) {
                Timer timer = new Timer();
                TimerTask timerTask = new TimerTask() {
                    @Override
                    public void run() {
                        if (scanYBX != null || (MyApplication.dev != -1 && MyApplication.dev != Constants.YBX)) {
                            if (scanYBX != null) {
                                IntentFilter filter = new IntentFilter();
                                int[] idbuf = new int[]{PropertyID.WEDGE_INTENT_ACTION_NAME, PropertyID.WEDGE_INTENT_DATA_STRING_TAG};
                                String[] value_buf = scanYBX.getParameterString(idbuf);
                                if (value_buf != null && value_buf[0] != null && !value_buf[0].equals("")) {
                                    filter.addAction(value_buf[0]);
                                } else {
                                    filter.addAction(ACTION_DECODE);
                                }
//            filter.addAction(ACTION_CAPTURE_IMAGE);
                                ContextCompat.registerReceiver(activity, callBack, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
                            }
                            timer.cancel();
                        }

                    }
                };
                timer.schedule(timerTask, 0, 200);
            }
        }

        if (register && scanYBX != null) {
            IntentFilter filter = new IntentFilter();
            int[] idbuf = new int[]{PropertyID.WEDGE_INTENT_ACTION_NAME, PropertyID.WEDGE_INTENT_DATA_STRING_TAG};
            String[] value_buf = scanYBX.getParameterString(idbuf);
            if (value_buf != null && value_buf[0] != null && !value_buf[0].equals("")) {
                filter.addAction(value_buf[0]);
            } else {
                filter.addAction(ACTION_DECODE);
            }
            ContextCompat.registerReceiver(activity, callBack, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
        } else if (scanYBX != null) {
            scanYBX.stopDecode();
            activity.unregisterReceiver(callBack);
        }
    }

    /**
     * 开始扫描
     */
    public void startScanning() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                switch (MyApplication.dev) {
                    case Constants.CW:
                        //成为
                        scanCW.startScan();
                        isQrRead = true;
                        break;
                    case Constants.YBX:
                        //优博讯
                        scanYBX.startDecode();
                        isQrRead = true;
                        break;
                    case Constants.Dj:
                        //东集
                        scanDj.startScan();
                        isQrRead = true;
                        break;

                }
            }
        }).start();
    }

    /**
     * 结束扫描
     */
    public void stopScanning() {
        isQrRead = false;
        new Thread(new Runnable() {
            @Override
            public void run() {
                switch (MyApplication.dev) {
                    case Constants.CW:
                        //成为
                        scanCW.stopScan();
                        break;
                    case Constants.YBX:
                        //优博讯
                        scanYBX.stopDecode();
                        break;
                    case Constants.Dj:
                        //东集
                        scanDj.stopScan();
                        break;
                }
            }
        }).start();
    }


    public Boolean getQrRead() {
        return isQrRead;
    }

    public void setQrRead(Boolean qrRead) {
        isQrRead = qrRead;
    }
}
