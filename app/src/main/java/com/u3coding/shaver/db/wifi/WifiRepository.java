package com.u3coding.shaver.db.wifi;

import android.app.Application;

import com.u3coding.shaver.db.PointRoomDatabase;
import com.u3coding.shaver.db.wifi.WifiDAO;

import java.util.List;

public class WifiRepository {

    private List<Wifi> mAllMyWifis;
    private WifiDAO mWifiDao;
    private static WifiRepository instance;

    public static WifiRepository getInstance(final Application application){
        if (instance == null){
        instance = new WifiRepository(application);
        }
        return instance;
    }
   private WifiRepository(Application application) {
        PointRoomDatabase db = PointRoomDatabase.getDatabase(application);
        mWifiDao = db.wifiDAO();
    }
    public List<Wifi> getAllWifis() {
        return mWifiDao.getAllWifis();
    }
    public void insert (Wifi myWifi) {
        mWifiDao.insert(myWifi);
    }
    public int find(String name,String ssid){
      return  mWifiDao.find(name,ssid);
    }
    public String findname(String ssid){
      return  mWifiDao.findname(ssid);
    }
    public void delete(String wifiSSID){
        mWifiDao.delete(wifiSSID);
    }
}
