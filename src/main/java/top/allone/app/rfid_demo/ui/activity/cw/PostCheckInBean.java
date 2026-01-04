package top.allone.app.rfid_demo.ui.activity.cw;

public class PostCheckInBean {


    private String sn;
    private String antennaPort;
    private String epcHex;
    private String timestamp;
    private String qrcode;
    private String reMark;

    public PostCheckInBean(String sn, String antennaPort, String epcHex, String timestamp, String qrcode, String reMark) {
        this.sn = sn;
        this.antennaPort = antennaPort;
        this.epcHex = epcHex;
        this.timestamp = timestamp;
        this.qrcode = qrcode;
        this.reMark = reMark;
    }

    public String getSn() {
        return sn;
    }

    public void setSn(String sn) {
        this.sn = sn;
    }

    public String getAntennaPort() {
        return antennaPort;
    }

    public void setAntennaPort(String antennaPort) {
        this.antennaPort = antennaPort;
    }

    public String getEpcHex() {
        return epcHex;
    }

    public void setEpcHex(String epcHex) {
        this.epcHex = epcHex;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getQrcode() {
        return qrcode;
    }

    public void setQrcode(String qrcode) {
        this.qrcode = qrcode;
    }

    public String getReMark() {
        return reMark;
    }

    public void setReMark(String reMark) {
        this.reMark = reMark;
    }
}
