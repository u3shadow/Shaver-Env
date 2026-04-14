package com.u3coding.shaver.service;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.wifi.SupplicantState;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.List;

public final class ManualApplyCoordinator {
    public static final String ACTION_MANUAL_APPLY = "com.u3coding.shaver.action.MANUAL_APPLY";
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final String UNKNOWN_SSID = "<unknown ssid>";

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
        WifiSnapshot snapshot = readWifiSnapshot(appContext);
        String wifiName = resolveWifiNameForApply(appContext, snapshot);
        int status = (!wifiName.isEmpty() && snapshot.connected)
                ? ConfigChangeRunner.CONNECT
                : ConfigChangeRunner.DISCONNECT;
        if (status == ConfigChangeRunner.DISCONNECT) {
            wifiName = "";
        }
        return ConfigChangeRunner.apply(appContext, status, wifiName);
    }

    public static ConfigChangeRunner.ApplyResult applyCurrentWifiStateWithRetry(
            Context context,
            int attempts,
            long intervalMs
    ) {
        Context appContext = context.getApplicationContext();
        int safeAttempts = Math.max(1, attempts);
        WifiSnapshot snapshot = readWifiSnapshot(appContext);
        for (int i = 0; i < safeAttempts; i++) {
            snapshot = readWifiSnapshot(appContext);
            if (snapshot.connected && !snapshot.ssid.isEmpty()) {
                break;
            }
            if (i < safeAttempts - 1) {
                sleep(intervalMs);
            }
        }
        String wifiName = resolveWifiNameForApply(appContext, snapshot);
        int status = (!wifiName.isEmpty() && snapshot.connected)
                ? ConfigChangeRunner.CONNECT
                : ConfigChangeRunner.DISCONNECT;
        if (status == ConfigChangeRunner.DISCONNECT) {
            wifiName = "";
        }
        return ConfigChangeRunner.apply(appContext, status, wifiName);
    }

    private static String resolveWifiNameForApply(Context context, WifiSnapshot snapshot) {
        if (!snapshot.connected) {
            return "";
        }
        if (!snapshot.ssid.isEmpty()) {
            return snapshot.ssid;
        }
        return safe(context.getSharedPreferences("wifi", 0).getString("RECENT_WIFI", ""));
    }

    private static WifiSnapshot readWifiSnapshot(Context context) {
        String ssid = getCurrentWifiSsid(context);
        boolean connected = isWifiConnectedByConnectivity(context) || isWifiConnectedByWifiManager(context);
        return new WifiSnapshot(connected, ssid);
    }

    private static boolean isWifiConnectedByConnectivity(Context context) {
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

    private static boolean isWifiConnectedByWifiManager(Context context) {
        WifiManager wifiManager =
                (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        if (wifiManager == null) {
            return false;
        }
        WifiInfo wifiInfo = wifiManager.getConnectionInfo();
        if (wifiInfo == null) {
            return false;
        }
        int networkId = wifiInfo.getNetworkId();
        SupplicantState state = wifiInfo.getSupplicantState();
        return networkId != -1 && (state == SupplicantState.COMPLETED || state == SupplicantState.ASSOCIATED);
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
            ssid = "";
        }
        String normalized = ssid.replace("\"", "").trim();
        if (!normalized.isEmpty() && !UNKNOWN_SSID.equalsIgnoreCase(normalized)) {
            return normalized;
        }
        return findSsidByNetworkId(wifiManager, wifiInfo.getNetworkId());
    }

    private static String findSsidByNetworkId(WifiManager wifiManager, int networkId) {
        if (networkId == -1) {
            return "";
        }
        try {
            List<WifiConfiguration> configuredNetworks = wifiManager.getConfiguredNetworks();
            if (configuredNetworks == null) {
                return "";
            }
            for (WifiConfiguration config : configuredNetworks) {
                if (config != null && config.networkId == networkId) {
                    String ssid = config.SSID == null ? "" : config.SSID.replace("\"", "").trim();
                    if (!ssid.isEmpty() && !UNKNOWN_SSID.equalsIgnoreCase(ssid)) {
                        return ssid;
                    }
                    break;
                }
            }
        } catch (Exception ignore) {
        }
        return "";
    }

    private static void sleep(long intervalMs) {
        if (intervalMs <= 0) {
            return;
        }
        try {
            Thread.sleep(intervalMs);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static final class WifiSnapshot {
        final boolean connected;
        final String ssid;

        WifiSnapshot(boolean connected, String ssid) {
            this.connected = connected;
            this.ssid = ssid == null ? "" : ssid;
        }
    }
}
