package top.allone.app.rfid_demo.dao.entity;

import androidx.room.ColumnInfo;
import androidx.room.PrimaryKey;

public class BaseEntity {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    public int id;

    @ColumnInfo(name = "created_time")
    public long createdTime;

    @ColumnInfo(name = "updated_time")
    public long updatedTime;

    public BaseEntity() {
        this.createdTime = System.currentTimeMillis();
        this.updatedTime = System.currentTimeMillis();
    }

    public void updateTimestamp() {
        this.updatedTime = System.currentTimeMillis();
    }

}
