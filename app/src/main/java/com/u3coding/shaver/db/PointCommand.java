package com.u3coding.shaver.db;

import android.arch.persistence.room.ColumnInfo;
import android.arch.persistence.room.Entity;
import android.arch.persistence.room.ForeignKey;
import android.arch.persistence.room.PrimaryKey;

import org.jetbrains.annotations.NotNull;

import java.io.Serializable;
import java.util.NavigableMap;

@Entity(tableName = "point_command")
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

    @PrimaryKey(autoGenerate = true)
    @NotNull
    private int id;
    @ColumnInfo(name = "pointname")
    private String pointname;
    @ColumnInfo(name = "autolight")
    private int autolight;

    public int getAction() {
        return action;
    }

    public void setAction(int action) {
        this.action = action;
    }

    @ColumnInfo(name = "action")
    private int action;
}
