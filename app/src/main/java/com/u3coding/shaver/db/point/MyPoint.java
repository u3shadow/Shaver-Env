package com.u3coding.shaver.db.point;

import android.arch.persistence.room.ColumnInfo;
import android.arch.persistence.room.Entity;
import android.arch.persistence.room.PrimaryKey;

import org.jetbrains.annotations.NotNull;

import java.io.Serializable;

@Entity(tableName = "point_table")
public class MyPoint implements Serializable {
    @NotNull
    public String getPointname() {
        return pointname;
    }

    public void setPointname(@NotNull String pointname) {
        this.pointname = pointname;
    }

    @PrimaryKey
    @NotNull
    @ColumnInfo(name = "pointname")
    private String pointname;

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongtitude() {
        return longtitude;
    }

    public void setLongtitude(double longtitude) {
        this.longtitude = longtitude;
    }

    @ColumnInfo(name = "latitude")
    private double latitude;
    @ColumnInfo(name = "longtitude")
    private double longtitude;
}
