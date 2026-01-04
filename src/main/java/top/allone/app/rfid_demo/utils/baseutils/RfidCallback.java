package top.allone.app.rfid_demo.utils.baseutils;

import android.util.Log;

import com.rscja.deviceapi.entity.UHFTAGInfo;
import com.rscja.deviceapi.interfaces.IUHFInventoryCallback;
import com.seuic.uhf.EPC;
import com.seuic.uhf.IReadTagsListener;
import com.ubx.usdk.rfid.aidl.IRfidCallback;

import org.greenrobot.eventbus.EventBus;

import java.util.List;

import top.allone.app.rfid_demo.bean.EventRfidBean;
import top.allone.app.rfid_demo.common.Constants;


public class RfidCallback implements IUHFInventoryCallback, IRfidCallback, IReadTagsListener {

    //成为
    @Override
    public void callback(UHFTAGInfo uhftagInfo) {
        workEpc(uhftagInfo.getEPC(), uhftagInfo.getTid(), uhftagInfo.getRssi());
    }

    //优博讯
    @Override
    public void onInventoryTag(String EPC, final String TID, final String strRSSI) {
        workEpc(EPC, TID, strRSSI);
    }


    /**
     * 优博讯
     * 盘存结束回调(Inventory Command Operate End)
     */
    @Override
    public void onInventoryTagEnd() {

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


    //东集
    @Override
    public void tagsRead(List<EPC> list) {
        for (EPC epc : list) {
            workEpc(epc.getId(), epc.getEmbeded(), String.valueOf(epc.rssi));
        }
    }
}
