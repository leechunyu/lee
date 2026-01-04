package top.allone.app.rfid_demo.bean;

public class EventRfidBean {

    /**
     * 分类码
     */
    private int sequent;
    /**
     * 状态码
     * -1:错误
     * 0:成功
     */
    private int code;

    private String epc;
    private String tid;
    private String rssi;


    public int getSequent() {
        return sequent;
    }

    public void setSequent(int sequent) {
        this.sequent = sequent;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getEpc() {
        return epc;
    }

    public void setEpc(String epc) {
        this.epc = epc;
    }

    public String getTid() {
        return tid;
    }

    public void setTid(String tid) {
        this.tid = tid;
    }

    public String getRssi() {
        return rssi;
    }

    public void setRssi(String rssi) {
        this.rssi = rssi;
    }
}
