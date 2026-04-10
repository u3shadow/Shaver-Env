package com.u3coding.shaver.service;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ManualApplyCoordinator {
    public static final String ACTION_MANUAL_APPLY = "com.u3coding.shaver.action.MANUAL_APPLY";
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    private ManualApplyCoordinator() {
    }

    public static void triggerAsync(Context context) {
        final Context appContext = context.getApplicationContext();
        EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                ConfigChangeRunner.ApplyResult result = applyCurrentWifiState(appContext);
                ManualApplyNotification.showResult(appContext, result);
            }
        });
    }

    public static ConfigChangeRunner.ApplyResult applyCurrentWifiState(Context context) {
        Context appContext = context.getApplicationContext();
        boolean wifiConnected = isWifiConnected(appContext);
        int status = wifiConnected ? ConfigChangeRunner.CONNECT : ConfigChangeRunner.DISCONNECT;
        String wifiName = wifiConnected ? getCurrentWifiSsid(appContext) : "";
        return ConfigChangeRunner.apply(appContext, status, wifiName);
    }

    private static boolean isWifiConnected(Context context) {
        ConnectivityManager connectivityManager =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager == null) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Network activeNetwork = connectivityManager.getActiveNetwork();
            if (activeNetwork == null) {
                return false;
            }
            NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(activeNetwork);
            return capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
        }
        NetworkInfo wifiInfo = connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
        return wifiInfo != null && wifiInfo.isConnected();
    }

    private static String getCurrentWifiSsid(Context context) {
        WifiManager wifiManager =
                (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        if (wifiManager == null) {
            return "";
        }
        WifiInfo wifiInfo = wifiManager.getConnectionInfo();
        if (wifiInfo == null) {
            return "";
        }
        String ssid = wifiInfo.getSSID();
        if (ssid == null) {
            return "";
        }
        return ssid.replace("\"", "").trim();
    }
}
