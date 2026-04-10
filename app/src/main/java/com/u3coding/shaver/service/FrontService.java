package com.u3coding.shaver.service;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.NetworkRequest;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.support.annotation.Nullable;

import com.u3coding.shaver.R;
import com.u3coding.shaver.view.PointListActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FrontService extends Service {
    private static final int NOTIFY_ID = 1;
    private static final String CHANNEL_ID = "shaver_foreground_service";
    private static final long WIFI_POLL_INTERVAL_MS = 20000L;
    public static final String EXTRA_WIFI_ALIAS = "extra_wifi_alias";
    public static final String EXTRA_WIFI_NAME = "extra_wifi_name";
    public static final String EXTRA_WIFI_STATE = "extra_wifi_state";
    private static final int STATUS_CONNECT = 0;
    private static final int STATUS_DISCONNECT = 1;
    private String latestStatusText;
    private ConnectivityManager connectivityManager;
    private ConnectivityManager.NetworkCallback networkCallback;
    private boolean networkCallbackRegistered = false;
    private final Handler monitorHandler = new Handler(Looper.getMainLooper());
    private boolean monitorStarted = false;
    private boolean hasSnapshot = false;
    private boolean lastWifiConnected = false;
    private String lastWifiSsid = "";
    private final ExecutorService applyExecutor = Executors.newSingleThreadExecutor();

    public FrontService() {
    }

    public static void start(Context context) {
        Intent intent = new Intent(context, FrontService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent);
        } else {
            context.startService(intent);
        }
    }

    public static void updateStatus(Context context, String wifiAlias, String wifiName, int wifiState) {
        Intent intent = new Intent(context, FrontService.class);
        intent.putExtra(EXTRA_WIFI_ALIAS, wifiAlias);
        intent.putExtra(EXTRA_WIFI_NAME, wifiName);
        intent.putExtra(EXTRA_WIFI_STATE, wifiState);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent);
        } else {
            context.startService(intent);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        ensureWifiMonitorStarted();
        createNotificationChannelIfNeeded();
        updateStatusTextFromIntent(intent);
        Intent notiIntent = new Intent(this, PointListActivity.class);
        int pendingIntentFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            pendingIntentFlags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, notiIntent, pendingIntentFlags);
        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder = new Notification.Builder(this, CHANNEL_ID);
        } else {
            builder = new Notification.Builder(this);
        }
        Notification notification = builder
                .setContentIntent(pendingIntent)
                .setSmallIcon(R.drawable.ic_stat_wifi_scene)
                .setContentTitle(getString(R.string.app_name))
                .setContentText(getCurrentStatusText())
                .setTicker(getCurrentStatusText())
                .setStyle(new Notification.BigTextStyle().bigText(getCurrentStatusText()))
                .setOngoing(true)
                .build();
        startForeground(NOTIFY_ID, notification);
        return START_STICKY;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        ensureWifiMonitorStarted();
    }

    private void updateStatusTextFromIntent(Intent intent) {
        if (intent == null || !intent.hasExtra(EXTRA_WIFI_STATE)) {
            return;
        }
        int state = intent.getIntExtra(EXTRA_WIFI_STATE, STATUS_CONNECT);
        String alias = safe(intent.getStringExtra(EXTRA_WIFI_ALIAS));
        String wifiName = cleanupWifiName(safe(intent.getStringExtra(EXTRA_WIFI_NAME)));
        if (alias.isEmpty()) {
            alias = getString(R.string.front_service_unknown_alias);
        }
        if (wifiName.isEmpty()) {
            wifiName = getString(R.string.front_service_unknown_wifi);
        }
        String actionText = state == STATUS_CONNECT
                ? getString(R.string.front_service_action_enter)
                : getString(R.string.front_service_action_leave);
        latestStatusText = getString(R.string.front_service_status_format, alias, wifiName, actionText);
    }

    private String getCurrentStatusText() {
        if (latestStatusText == null || latestStatusText.trim().isEmpty()) {
            return getString(R.string.front_service_notification);
        }
        return latestStatusText;
    }

    private String cleanupWifiName(String wifiName) {
        return wifiName.replace("\"", "").trim();
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        super.onTaskRemoved(rootIntent);
        scheduleRestart();
    }

    @Override
    public void onDestroy() {
        stopWifiMonitor();
        applyExecutor.shutdownNow();
        super.onDestroy();
        scheduleRestart();
    }

    private void ensureWifiMonitorStarted() {
        if (monitorStarted) {
            return;
        }
        connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        registerNetworkCallbackIfPossible();
        startPollingFallback();
        monitorStarted = true;
        evaluateAndDispatchWifiState();
    }

    private void registerNetworkCallbackIfPossible() {
        if (connectivityManager == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
            return;
        }
        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(Network network) {
                evaluateAndDispatchWifiState();
            }

            @Override
            public void onLost(Network network) {
                evaluateAndDispatchWifiState();
            }

            @Override
            public void onCapabilitiesChanged(Network network, NetworkCapabilities networkCapabilities) {
                evaluateAndDispatchWifiState();
            }
        };
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                connectivityManager.registerDefaultNetworkCallback(networkCallback);
            } else {
                NetworkRequest request = new NetworkRequest.Builder()
                        .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                        .build();
                connectivityManager.registerNetworkCallback(request, networkCallback);
            }
            networkCallbackRegistered = true;
        } catch (Exception ignored) {
            networkCallbackRegistered = false;
            networkCallback = null;
        }
    }

    private void startPollingFallback() {
        monitorHandler.removeCallbacks(wifiPollTask);
        monitorHandler.postDelayed(wifiPollTask, WIFI_POLL_INTERVAL_MS);
    }

    private void stopWifiMonitor() {
        monitorHandler.removeCallbacks(wifiPollTask);
        if (networkCallbackRegistered && connectivityManager != null && networkCallback != null) {
            try {
                connectivityManager.unregisterNetworkCallback(networkCallback);
            } catch (Exception ignored) {
            }
        }
        networkCallbackRegistered = false;
        networkCallback = null;
        monitorStarted = false;
    }

    private final Runnable wifiPollTask = new Runnable() {
        @Override
        public void run() {
            evaluateAndDispatchWifiState();
            monitorHandler.postDelayed(this, WIFI_POLL_INTERVAL_MS);
        }
    };

    private void evaluateAndDispatchWifiState() {
        boolean connected = isWifiConnected();
        String ssid = connected ? getCurrentWifiSsid() : "";
        if (!hasSnapshot) {
            hasSnapshot = true;
            lastWifiConnected = connected;
            lastWifiSsid = ssid;
            dispatchWifiState(connected, ssid);
            return;
        }
        if (connected == lastWifiConnected && (!connected || ssid.equals(lastWifiSsid))) {
            return;
        }
        lastWifiConnected = connected;
        lastWifiSsid = ssid;
        dispatchWifiState(connected, ssid);
    }

    private void dispatchWifiState(boolean connected, String ssid) {
        final int status = connected ? STATUS_CONNECT : STATUS_DISCONNECT;
        final String wifiName = ssid;
        applyExecutor.execute(new Runnable() {
            @Override
            public void run() {
                ConfigChangeRunner.apply(FrontService.this, status, wifiName);
            }
        });
    }

    private boolean isWifiConnected() {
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

    private String getCurrentWifiSsid() {
        WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        if (wifiManager == null || wifiManager.getConnectionInfo() == null) {
            return "";
        }
        String ssid = wifiManager.getConnectionInfo().getSSID();
        return cleanupWifiName(safe(ssid));
    }

    private void scheduleRestart() {
        Intent restartIntent = new Intent(this, FrontService.class);
        int flags = PendingIntent.FLAG_ONE_SHOT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent restartServicePendingIntent =
                PendingIntent.getService(this, 1001, restartIntent, flags);
        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
        if (alarmManager != null) {
            long triggerAt = System.currentTimeMillis() + 3000;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, restartServicePendingIntent);
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAt, restartServicePendingIntent);
            }
        }
    }

    private void createNotificationChannelIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) {
            return;
        }
        NotificationChannel channel = manager.getNotificationChannel(CHANNEL_ID);
        if (channel != null) {
            return;
        }
        channel = new NotificationChannel(
                CHANNEL_ID,
                getString(R.string.front_service_channel_name),
                NotificationManager.IMPORTANCE_LOW
        );
        channel.setDescription(getString(R.string.front_service_channel_desc));
        channel.setShowBadge(false);
        manager.createNotificationChannel(channel);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
