package com.u3coding.shaver.db.command;

import android.arch.persistence.room.ColumnInfo;
import android.arch.persistence.room.Entity;

import org.jetbrains.annotations.NotNull;

import java.io.Serializable;

@Entity(tableName = "point_command",primaryKeys = {"pointname","action","wifiname"})
public class PointCommand implements Serializable{
    @NotNull
    public String getPointname() {
        return pointname;
    }

    public void setPointname(@NotNull String pointname) {
        this.pointname = pointname;
    }

    public int getAutolight() {
        return autolight;
    }

    public void setAutolight(int autolight) {
        this.autolight = autolight;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @NotNull
    private int id;
    @NotNull
    private String pointname;

    @NotNull
    public String getWifiname() {
        return wifiname;
    }

    public void setWifiname(@NotNull String wifiname) {
        this.wifiname = wifiname;
    }

    @NotNull
    @ColumnInfo(name = "wifiname")
    private String wifiname;
    @ColumnInfo(name = "autolight")
    private int autolight;

    public int getAction() {
        return action;
    }

    public void setAction(int action) {
        this.action = action;
    }
    @NotNull
    private int action;
    @ColumnInfo(name = "wifi")
    private int wifi;

    public int getWifi() {
        return wifi;
    }

    public void setWifi(int wifi) {
        this.wifi = wifi;
    }

    public int getGps() {
        return gps;
    }

    public void setGps(int gps) {
        this.gps = gps;
    }

    public int getShake() {
        return shake;
    }

    public void setShake(int shake) {
        this.shake = shake;
    }

    public int getBt() {
        return bt;
    }

    public void setBt(int bt) {
        this.bt = bt;
    }

    public int getSound() {
        return sound;
    }

    public void setSound(int sound) {
        this.sound = sound;
    }

    @ColumnInfo(name = "gps")
    private int gps;
    @ColumnInfo(name = "shake")
    private int shake;
    @ColumnInfo(name = "bt")
    private int bt;
    @ColumnInfo(name = "sound")
    private int sound;
}
