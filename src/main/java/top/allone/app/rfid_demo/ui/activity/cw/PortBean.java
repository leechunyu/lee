package top.allone.app.rfid_demo.ui.activity.cw;

public class PortBean {
    private String portName;
    private int portCode;
    private String remark;
    private int status;

    public PortBean() {
    }

    public PortBean(String portName, int portCode) {
        this.portName = portName;
        this.portCode = portCode;
    }

    public String getPortName() {
        return portName;
    }

    public void setPortName(String portName) {
        this.portName = portName;
    }

    public int getPortCode() {
        return portCode;
    }

    public void setPortCode(int portCode) {
        this.portCode = portCode;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }
}
