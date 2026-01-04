package top.allone.app.rfid_demo.bean;

public class EventBarcodeBean {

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

    /**
     * 二维码扫描结果
     */
    private String msg;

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

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
