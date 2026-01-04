package top.allone.app.rfid_demo.ui.activity.cw;

public class PostStartBean {


    private String type;
    private String backgroundInventory;
    private TagFilterBean tagFilter;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getBackgroundInventory() {
        return backgroundInventory;
    }

    public void setBackgroundInventory(String backgroundInventory) {
        this.backgroundInventory = backgroundInventory;
    }

    public TagFilterBean getTagFilter() {
        return tagFilter;
    }

    public void setTagFilter(TagFilterBean tagFilter) {
        this.tagFilter = tagFilter;
    }

    public static class TagFilterBean {
        private String tagMemoryBank;
        private int bitOffset;
        private int bitLength;
        private Object hexMask;

        public String getTagMemoryBank() {
            return tagMemoryBank;
        }

        public void setTagMemoryBank(String tagMemoryBank) {
            this.tagMemoryBank = tagMemoryBank;
        }

        public int getBitOffset() {
            return bitOffset;
        }

        public void setBitOffset(int bitOffset) {
            this.bitOffset = bitOffset;
        }

        public int getBitLength() {
            return bitLength;
        }

        public void setBitLength(int bitLength) {
            this.bitLength = bitLength;
        }

        public Object getHexMask() {
            return hexMask;
        }

        public void setHexMask(Object hexMask) {
            this.hexMask = hexMask;
        }
    }
}
