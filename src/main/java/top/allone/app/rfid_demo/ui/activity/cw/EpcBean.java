package top.allone.app.rfid_demo.ui.activity.cw;

import com.alibaba.fastjson.annotation.JSONField;

public class EpcBean {


    private int antennaPort;
    private int count;
    private String sn;
    private String epcHex;
    private String pcHex;
    private double rssi;
    private long timestamp;
    private int status;

    private String startModeName;
    private String stopModeName;
    private String qrcode;
    private String reMark;
    private String tidHex; // 添加tidHex字段
    private double frequencyPoint; // 添加frequencyPoint字段
    private int phase; // 添加phase字段

    public String getSn() {
        return sn;
    }

    public void setSn(String sn) {
        this.sn = sn;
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

    public String getStartModeName() {
        return startModeName;
    }

    public void setStartModeName(String startModeName) {
        this.startModeName = startModeName;
    }

    public String getStopModeName() {
        return stopModeName;
    }

    public void setStopModeName(String stopModeName) {
        this.stopModeName = stopModeName;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getAntennaPort() {
        return antennaPort;
    }

    public void setAntennaPort(int antennaPort) {
        this.antennaPort = antennaPort;
    }

    // 添加字符串类型的antennaPort字段setter方法，用于处理无效数值
    public void setAntennaPort(String antennaPort) {
        try {
            this.antennaPort = Integer.parseInt(antennaPort);
        } catch (NumberFormatException e) {
            // 当解析失败时，设置默认值
            this.antennaPort = 0;
        }
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    // 添加字符串类型的count字段setter方法，用于处理无效数值
    public void setCount(String count) {
        try {
            this.count = Integer.parseInt(count);
        } catch (NumberFormatException e) {
            // 当解析失败时，设置默认值
            this.count = 0;
        }
    }

    public String getEpcHex() {
        return epcHex;
    }

    public void setEpcHex(String epcHex) {
        this.epcHex = epcHex;
    }

    public String getPcHex() {
        return pcHex;
    }

    public void setPcHex(String pcHex) {
        this.pcHex = pcHex;
    }

    public double getRssi() {
        return rssi;
    }

    @JSONField(serialize = false, deserialize = false)
    public void setRssi(double rssi) {
        this.rssi = rssi;
    }

    // 添加字符串类型的rssi字段setter方法，用于处理无效数值
    public void setRssi(String rssi) {
        try {
            this.rssi = Double.parseDouble(rssi);
        } catch (NumberFormatException e) {
            // 当解析失败时，设置默认值
            this.rssi = 0.0;
        }
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    // 添加字符串类型的timestamp字段setter方法，用于处理无效数值
    public void setTimestamp(String timestamp) {
        try {
            this.timestamp = Long.parseLong(timestamp);
        } catch (NumberFormatException e) {
            // 当解析失败时，设置默认值
            this.timestamp = 0L;
        }
    }

    // 添加字符串类型的status字段setter方法，用于处理无效数值
    public void setStatus(String status) {
        try {
            this.status = Integer.parseInt(status);
        } catch (NumberFormatException e) {
            // 当解析失败时，设置默认值
            this.status = 0;
        }
    }

    // 添加tidHex字段的getter和setter方法
    public String getTidHex() {
        return tidHex;
    }

    public void setTidHex(String tidHex) {
        this.tidHex = tidHex;
    }

    // 添加frequencyPoint字段的getter和setter方法
    public double getFrequencyPoint() {
        return frequencyPoint;
    }

    @JSONField(serialize = false, deserialize = false)
    public void setFrequencyPoint(double frequencyPoint) {
        this.frequencyPoint = frequencyPoint;
    }

    public void setFrequencyPoint(String frequencyPoint) {
        try {
            this.frequencyPoint = Double.parseDouble(frequencyPoint);
        } catch (NumberFormatException e) {
            this.frequencyPoint = 0.0;
        }
    }

    // 添加phase字段的getter和setter方法
    public int getPhase() {
        return phase;
    }

    public void setPhase(int phase) {
        this.phase = phase;
    }

    public void setPhase(String phase) {
        try {
            this.phase = Integer.parseInt(phase);
        } catch (NumberFormatException e) {
            this.phase = 0;
        }
    }
}