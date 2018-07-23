package com.u3coding.shaver.db.wifi;

import android.arch.persistence.room.Dao;
import android.arch.persistence.room.Insert;
import android.arch.persistence.room.Query;


import java.util.List;

@Dao
public interface WifiDAO {
    @Insert
    void insert(Wifi myWifi);

    @Query("DELETE FROM wifi_table")
    void deleteAll();
    @Query("DELETE FROM wifi_table where wifiname = :wifiSSID")
    void delete(String wifiSSID);

    @Query("select count(*) FROM wifi_table where wifiname = :ssid and wifialias = :name")
    int find(String name,String ssid);
    @Query("SELECT * from wifi_table ORDER BY wifiname ASC")
    List<Wifi> getAllWifis();
    @Query("SELECT wifialias from wifi_table where wifiname = :ssid")
    String findname(String ssid);
}
