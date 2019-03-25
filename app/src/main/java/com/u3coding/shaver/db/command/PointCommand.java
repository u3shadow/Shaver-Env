package com.u3coding.shaver.db.command;

import android.arch.persistence.room.ColumnInfo;
import android.arch.persistence.room.Entity;
import android.arch.persistence.room.PrimaryKey;


import org.jetbrains.annotations.NotNull;

import java.io.Serializable;

@Entity(tableName = "point_command",primaryKeys = {"wifissid","action","wifialias"})
public class PointCommand implements Serializable{
    @NotNull
    public String getWifissid() {
        return wifissid;
    }

    public void setWifissid(@NotNull String wifissid) {
        this.wifissid = wifissid;
    }

    @NotNull
    @ColumnInfo(name = "wifissid")
    private String wifissid;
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
    public String getWifialias() {
        return wifialias;
    }

    public void setWifialias(@NotNull String wifialias) {
        this.wifialias = wifialias;
    }

    @NotNull
    @ColumnInfo(name = "wifialias")
    private String wifialias;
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

    public int getSoundlevel() {
        return soundlevel;
    }

    public void setSoundlevel(int soundlevel) {
        this.soundlevel = soundlevel;
    }

    public int getLightlevel() {
        return lightlevel;
    }

    public void setLightlevel(int lightlevel) {
        this.lightlevel = lightlevel;
    }

    @ColumnInfo(name = "soundlevel")
    private int soundlevel;
    @ColumnInfo(name = "lightlevel")
    private int lightlevel;

    public int getSoundlevelsp() {
        return soundlevelsp;
    }

    public void setSoundlevelsp(int soundlevelsp) {
        this.soundlevelsp = soundlevelsp;
    }

    public int getLightlevelsp() {
        return lightlevelsp;
    }

    public void setLightlevelsp(int lightlevelsp) {
        this.lightlevelsp = lightlevelsp;
    }

    @ColumnInfo(name = "soundlevelsp")
    private int soundlevelsp;
    @ColumnInfo(name = "lightlevelsp")
    private int lightlevelsp;
}
