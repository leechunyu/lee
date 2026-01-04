package top.allone.app.rfid_demo.bean;

import java.util.List;

public class PostPowerBean {


    // {"type":"Reader-updateBaseConfigurationRequest","antennaPower":[
    // {"antennaPort":1,"power":2},{"antennaPort":2,"power":1},
    // {"antennaPort":3,"power":1},{"antennaPort":4,"power":1}]}
    private String type;
    private List<AntennaPowerBean> antennaPower;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<AntennaPowerBean> getAntennaPower() {
        return antennaPower;
    }

    public void setAntennaPower(List<AntennaPowerBean> antennaPower) {
        this.antennaPower = antennaPower;
    }

    public static class AntennaPowerBean {
        private int antennaPort;
        private int power;

        public int getAntennaPort() {
            return antennaPort;
        }

        public void setAntennaPort(int antennaPort) {
            this.antennaPort = antennaPort;
        }

        public int getPower() {
            return power;
        }

        public void setPower(int power) {
            this.power = power;
        }
    }
}
