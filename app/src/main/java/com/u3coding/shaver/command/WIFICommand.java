package com.u3coding.shaver.command;

import android.content.Context;
import android.media.AudioManager;
import android.net.wifi.WifiManager;

import com.u3coding.shaver.db.PointCommand;

public class WIFICommand extends BaseCommand {
    public WIFICommand(PointCommand command, Context context) {
        super(command,context);
    }

    @Override
    public void setConfigName() {
        this.configName = WIFI;
    }

    @Override
    public void open() {
        WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        wifiManager.setWifiEnabled(true);
    }

    @Override
    public void close() {
        WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        wifiManager.setWifiEnabled(false);

    }
}
