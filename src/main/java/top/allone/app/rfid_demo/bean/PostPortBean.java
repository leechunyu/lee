package top.allone.app.rfid_demo.bean;

import java.util.List;

public class PostPortBean {

    //{"type":"Reader-updateBaseConfigurationRequest","antennaEnabledState":[
// {"antennaPort":1,"enable":true},
// {"antennaPort":2,"enable":true},
// {"antennaPort":3,"enable":true},
// {"antennaPort":4,"enable":true},
// {"antennaPort":5,"enable":false},
// {"antennaPort":6,"enable":false},
// {"antennaPort":7,"enable":false},
// {"antennaPort":8,"enable":false}]}
    private String type;
    private List<AntennaEnabledStateBean> antennaEnabledState;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<AntennaEnabledStateBean> getAntennaEnabledState() {
        return antennaEnabledState;
    }

    public void setAntennaEnabledState(List<AntennaEnabledStateBean> antennaEnabledState) {
        this.antennaEnabledState = antennaEnabledState;
    }

    public static class AntennaEnabledStateBean {
        private int antennaPort;
        private boolean enable;

        public int getAntennaPort() {
            return antennaPort;
        }

        public void setAntennaPort(int antennaPort) {
            this.antennaPort = antennaPort;
        }

        public boolean isEnable() {
            return enable;
        }

        public void setEnable(boolean enable) {
            this.enable = enable;
        }
    }
}
