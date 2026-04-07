package com.u3coding.shaver.service;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.support.annotation.Nullable;

import com.u3coding.shaver.R;
import com.u3coding.shaver.view.PointListActivity;

public class FrontService extends Service {
    private static final int NOTIFY_ID = 1;
    private static final String CHANNEL_ID = "shaver_foreground_service";
    public static final String EXTRA_WIFI_ALIAS = "extra_wifi_alias";
    public static final String EXTRA_WIFI_NAME = "extra_wifi_name";
    public static final String EXTRA_WIFI_STATE = "extra_wifi_state";
    private static final int STATUS_CONNECT = 0;
    private static final int STATUS_DISCONNECT = 1;
    private String latestStatusText;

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
        super.onDestroy();
        scheduleRestart();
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
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, restartServicePendingIntent);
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
