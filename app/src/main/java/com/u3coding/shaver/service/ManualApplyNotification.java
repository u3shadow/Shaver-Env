package com.u3coding.shaver.service;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.support.v4.app.NotificationCompat;
import android.support.v4.app.NotificationManagerCompat;

import com.u3coding.shaver.R;
import com.u3coding.shaver.receiver.ManualApplyReceiver;
import com.u3coding.shaver.view.PointListActivity;

public final class ManualApplyNotification {
    private static final String CHANNEL_ID = "shaver_manual_apply";
    private static final int NOTIFY_ID = 2201;

    private ManualApplyNotification() {
    }

    public static void showResult(Context context, ConfigChangeRunner.ApplyResult result) {
        Context appContext = context.getApplicationContext();
        createChannelIfNeeded(appContext);

        Intent actionIntent = new Intent(appContext, ManualApplyReceiver.class);
        actionIntent.setAction(ManualApplyCoordinator.ACTION_MANUAL_APPLY);
        PendingIntent actionPendingIntent = PendingIntent.getBroadcast(
                appContext,
                100,
                actionIntent,
                pendingFlags()
        );

        Intent openIntent = new Intent(appContext, PointListActivity.class);
        PendingIntent openPendingIntent = PendingIntent.getActivity(
                appContext,
                101,
                openIntent,
                pendingFlags()
        );

        String contentText = buildStatusText(appContext, result);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(appContext, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_wifi_scene)
                .setContentTitle(appContext.getString(R.string.app_name))
                .setContentText(contentText)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(contentText))
                .setAutoCancel(true)
                .setOnlyAlertOnce(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(openPendingIntent)
                .addAction(
                        R.drawable.ic_stat_wifi_scene,
                        appContext.getString(R.string.manual_apply_action),
                        actionPendingIntent
                );
        NotificationManagerCompat.from(appContext).notify(NOTIFY_ID, builder.build());
    }

    private static String buildStatusText(Context context, ConfigChangeRunner.ApplyResult result) {
        String alias = safe(result.wifiAlias);
        if (alias.isEmpty()) {
            alias = context.getString(R.string.front_service_unknown_alias);
        }
        String wifiName = safe(result.wifiName);
        if (wifiName.isEmpty()) {
            wifiName = context.getString(R.string.front_service_unknown_wifi);
        }
        String actionText = result.status == ConfigChangeRunner.CONNECT
                ? context.getString(R.string.front_service_action_enter)
                : context.getString(R.string.front_service_action_leave);
        String statusText = context.getString(R.string.front_service_status_format, alias, wifiName, actionText);
        if (!result.applied) {
            return statusText + " - " + context.getString(R.string.manual_apply_no_match);
        }
        return statusText;
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static int pendingFlags() {
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return flags;
    }

    private static void createChannelIfNeeded(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) {
            return;
        }
        NotificationChannel channel = manager.getNotificationChannel(CHANNEL_ID);
        if (channel != null) {
            return;
        }
        channel = new NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.manual_apply_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
        );
        channel.setDescription(context.getString(R.string.manual_apply_channel_desc));
        manager.createNotificationChannel(channel);
    }
}
