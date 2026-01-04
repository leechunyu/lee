package top.allone.app.rfid_demo.ui.activity.cw;

import java.util.ArrayList;
import java.util.List;

public class ModeBean {
    private List<PortBean> portBeans;
    private String name;
    private boolean isChecked;

    private List<EpcBean> epcBeans;

    public List<EpcBean> getEpcBeans() {
        // 确保不会返回null
        if (epcBeans == null) {
            epcBeans = new ArrayList<>();
        }
        return epcBeans;
    }

    public void setEpcBeans(List<EpcBean> epcBeans) {
        this.epcBeans = epcBeans;
    }

    public ModeBean() {
    }

    public ModeBean(String name) {
        this.name = name;
    }

    public List<PortBean> getPortBeans() {
        // 确保不会返回null
        if (portBeans == null) {
            portBeans = new ArrayList<>();
        }
        return portBeans;
    }

    public void setPortBeans(List<PortBean> portBeans) {
        this.portBeans = portBeans;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isChecked() {
        return isChecked;
    }

    public void setChecked(boolean checked) {
        isChecked = checked;
    }
}