package com.u3coding.shaver.db.wifi;

import android.arch.persistence.room.ColumnInfo;
import android.arch.persistence.room.Entity;
import android.arch.persistence.room.PrimaryKey;

import org.jetbrains.annotations.NotNull;

import java.io.Serializable;

@Entity(tableName = "wifi_table")
public class Wifi implements Serializable {
    @NotNull
    public String getWifiname() {
        return wifiname;
    }

    public void setWifiname(@NotNull String wifiname) {
        this.wifiname = wifiname;
    }

    @NotNull
    public String getWifialias() {
        return wifialias;
    }

    public void setWifialias(@NotNull String wifialias) {
        this.wifialias = wifialias;
    }

    @NotNull
    @ColumnInfo(name = "wifialias")
    private String wifialias;
    @PrimaryKey
    @NotNull
    @ColumnInfo(name = "wifiname")
    private String wifiname;

}
