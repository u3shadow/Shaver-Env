package com.u3coding.shaver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.NetworkInfo;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.util.Log;

import com.u3coding.shaver.service.ChangeConfigService;

import java.util.List;

import static android.content.Context.WIFI_SERVICE;
import static com.u3coding.shaver.service.ChangeConfigService.WIFI_NAME;
import static com.u3coding.shaver.service.ChangeConfigService.WIFI_STATE;

public class WifiStateRecevier extends BroadcastReceiver{
    @Override
    public void onReceive(Context context, Intent intent) {
        String TAG = "wifistate";
        if (intent.getAction().equals(WifiManager.NETWORK_STATE_CHANGED_ACTION)) {
            Bundle bundle = intent.getExtras();
            Intent mIntent = new Intent(context,ChangeConfigService.class);
            mIntent.putExtras(bundle);
            NetworkInfo info = intent.getParcelableExtra(WifiManager.EXTRA_NETWORK_INFO);
            if (info.getState().equals(NetworkInfo.State.DISCONNECTED)) {
                Log.i(TAG, "wifi断开");
                mIntent.putExtra(WIFI_STATE,1);
                ServiceStater.getInstance().startService(context,mIntent);
            } else if (info.getState().equals(NetworkInfo.State.CONNECTED)) {
                WifiManager my_wifiManager = ((WifiManager)context.getSystemService(WIFI_SERVICE));
                assert my_wifiManager != null;
                WifiInfo wifiInfo = my_wifiManager.getConnectionInfo();
                String ssid = wifiInfo.getSSID();
                int networkId = wifiInfo.getNetworkId();
                List<WifiConfiguration> configuredNetworks = my_wifiManager.getConfiguredNetworks();
                for (WifiConfiguration wifiConfiguration:configuredNetworks){
                    if (wifiConfiguration.networkId==networkId){
                        ssid=wifiConfiguration.SSID;
                        break;
                    }
                }
                Log.i(TAG, "连接到网络 " + wifiInfo.getSSID());
                mIntent.putExtra(WIFI_STATE,0);
                mIntent.putExtra(WIFI_NAME,ssid);
                ServiceStater.getInstance().startService(context,mIntent);
            }
        }
    }
}
