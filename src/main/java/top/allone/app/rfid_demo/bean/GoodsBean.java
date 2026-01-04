package top.allone.app.rfid_demo.bean;


public class GoodsBean {
    /**
     * 商品id
     */
    private Long prodId;

    /**
     * 商品名称
     */
    private String prodName;

    /**
     * 商品主图URL
     */
    private String mainPic;

    /**
     * 商品单价
     */
    private String price;

    /**
     * 商品数量
     */
    private Long quantity;

    private String createTime;

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public Long getProdId() {
        return prodId;
    }

    public void setProdId(Long prodId) {
        this.prodId = prodId;
    }

    public String getProdName() {
        return prodName;
    }

    public void setProdName(String prodName) {
        this.prodName = prodName;
    }

    public String getMainPic() {
        return mainPic;
    }

    public void setMainPic(String mainPic) {
        this.mainPic = mainPic;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public Long getQuantity() {
        return quantity;
    }

    public void setQuantity(Long quantity) {
        this.quantity = quantity;
    }
}
