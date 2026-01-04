package top.allone.app.rfid_demo.utils.baseutils;


import static android.device.ScanManager.BARCODE_LENGTH_TAG;
import static android.device.ScanManager.BARCODE_STRING_TAG;
import static android.device.ScanManager.DECODE_DATA_TAG;
import static com.ubx.usdk.util.ConvertUtils.bytesToHexString;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.rscja.barcode.BarcodeDecoder;
import com.rscja.deviceapi.entity.BarcodeEntity;
import com.seuic.scanner.DecodeInfo;
import com.seuic.scanner.DecodeInfoCallBack;

import org.greenrobot.eventbus.EventBus;


import top.allone.app.rfid_demo.bean.EventBarcodeBean;
import top.allone.app.rfid_demo.common.Constants;
import top.allone.app.mylibrary.util.LogUtil;

public class BarcodeSanCallBack extends BroadcastReceiver implements BarcodeDecoder.DecodeCallback, DecodeInfoCallBack {
    @Override
    public void onDecodeComplete(BarcodeEntity barcodeEntity) {
        LogUtil.e("测试barcodeDecoder扫码返回：" + barcodeEntity.getBarcodeData());
        //二维码数据返回
        if (barcodeEntity.getResultCode() == BarcodeDecoder.DECODE_SUCCESS) {
            //二维码QR数据
            sendMsg(barcodeEntity.getBarcodeData(), true);
        } else {
            //识别出错、超时
            //页面状态返回到等待扫描状态
            sendMsg("", false);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        LogUtil.e("测试barcodeDecoder扫码返回action：" + action);
        // 获取二维码数据
        //获取扫描结果，byte[]数组
        byte[] barcode = intent.getByteArrayExtra(DECODE_DATA_TAG);
        //获取扫描结果长度
        int barcodeLen = intent.getIntExtra(BARCODE_LENGTH_TAG, 0);
        //获扫描结果取string类型的字符串
        String barcodeStr = intent.getStringExtra(BARCODE_STRING_TAG);
        String scanResult = new String(barcode, 0, barcodeLen);
        // print scan results.
        scanResult = " length：" + barcodeLen + "\nbarcode：" + scanResult + "\nbytesToHexString：" + bytesToHexString(barcode) + "\nbarcodeStr:" + barcodeStr;
        LogUtil.e("测试barcodeDecoder扫码返回scanResult：" + scanResult);

        sendMsg(barcodeStr, true);
    }

    //发送二维码扫描结果
    private void sendMsg(String msg, boolean isSuccess) {
        LogUtil.e("测试sendMsg扫码返回：" + msg);
        EventBarcodeBean eventBarcodeBean = new EventBarcodeBean();
        //二维码数据返回
        if (isSuccess) {
            //二维码QR数据
            eventBarcodeBean.setCode(Constants.EVENT_STATUS_SUCCESS);
            eventBarcodeBean.setMsg(msg);
            EventBus.getDefault().post(eventBarcodeBean);
        } else {
            //识别出错、超时
            //页面状态返回到等待扫描状态
            eventBarcodeBean.setCode(Constants.EVENT_STATUS_ERROR);
            EventBus.getDefault().post(eventBarcodeBean);
        }

    }

    //东集二维码返回
    @Override
    public void onDecodeComplete(DecodeInfo decodeInfo) {
        sendMsg(decodeInfo.barcode, true);
    }
}
