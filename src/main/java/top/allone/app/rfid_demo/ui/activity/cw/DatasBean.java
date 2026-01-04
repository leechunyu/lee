package top.allone.app.rfid_demo.ui.activity.cw;

import java.util.List;

public class DatasBean {
    private String sn;


    private List<EpcBean> data;

    public List<EpcBean> getData() {
        return data;
    }

    public void setData(List<EpcBean> data) {
        this.data = data;
    }

    public String getSn() {
        return sn;
    }

    public void setSn(String sn) {
        this.sn = sn;
    }
}
