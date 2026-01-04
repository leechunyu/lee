package top.allone.app.rfid_demo.dao.entity;// UserEntity.java

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;


@Entity(tableName = "users", indices = {@Index(value = {"epcHex"}, unique = true)})
public class UserEntity extends BaseEntity {
    public String name;

    public String email;

    public String phone;

    public String avatar;

    public String qrCode;
    public String participantCategory;
    private String updatedAt;
    public String status;
    private String sn;
    private String antennaPort;
    private String epcHex;
    private String timestamp;
    private String reMark;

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


    public String getReMark() {
        return reMark;
    }

    public void setReMark(String reMark) {
        this.reMark = reMark;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getQrCode() {
        return qrCode;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public String getParticipantCategory() {
        return participantCategory;
    }

    public void setParticipantCategory(String participantCategory) {
        this.participantCategory = participantCategory;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public UserEntity() {
        super();
    }

    @Ignore
    public UserEntity(String name, String email) {
        this();
        this.name = name;
        this.email = email;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
}