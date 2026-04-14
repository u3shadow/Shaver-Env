package com.u3coding.shaver.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.view.View;
import android.widget.RemoteViews;

import com.u3coding.shaver.R;
import com.u3coding.shaver.service.ConfigChangeRunner;
import com.u3coding.shaver.service.ManualApplyCoordinator;
import com.u3coding.shaver.service.ManualApplyNotification;

public class ManualApplyWidgetProvider extends AppWidgetProvider {
    private static final String ACTION_WIDGET_APPLY = "com.u3coding.shaver.action.WIDGET_APPLY";
    private static final long RESULT_HOLD_MS = 1000L;
    private static final int STATE_NORMAL = 0;
    private static final int STATE_LOADING = 1;
    private static final int STATE_SUCCESS = 2;
    private static final int STATE_FAIL = 3;

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (intent == null || !ACTION_WIDGET_APPLY.equals(intent.getAction())) {
            return;
        }
        final int widgetId = intent.getIntExtra(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID
        );
        final PendingResult pendingResult = goAsync();
        final Context appContext = context.getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    setWidgetState(appContext, widgetId, STATE_LOADING);
                    ConfigChangeRunner.ApplyResult result =
                            ManualApplyCoordinator.applyCurrentWifiStateWithRetry(appContext, 10, 500L);
                    ManualApplyNotification.showResult(appContext, result);
                    setWidgetState(appContext, widgetId, result.applied ? STATE_SUCCESS : STATE_FAIL);
                    sleepQuietly(RESULT_HOLD_MS);
                    setWidgetState(appContext, widgetId, STATE_NORMAL);
                } finally {
                    pendingResult.finish();
                }
            }
        }, "widget-apply").start();
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, appWidgetId, STATE_NORMAL);
        }
    }

    public static void refreshAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        ComponentName componentName = new ComponentName(context, ManualApplyWidgetProvider.class);
        int[] widgetIds = manager.getAppWidgetIds(componentName);
        for (int widgetId : widgetIds) {
            updateSingleWidget(context, manager, widgetId, STATE_NORMAL);
        }
    }

    private static void updateSingleWidget(Context context, AppWidgetManager manager, int widgetId, int state) {
        RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.widget_manual_apply);
        Intent intent = new Intent(context, ManualApplyWidgetProvider.class);
        intent.setAction(ACTION_WIDGET_APPLY);
        intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                widgetId,
                intent,
                pendingFlags()
        );
        remoteViews.setOnClickPendingIntent(R.id.widget_root, pendingIntent);
        applyState(remoteViews, state);
        manager.updateAppWidget(widgetId, remoteViews);
    }

    private static void setWidgetState(Context context, int widgetId, int state) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            ComponentName componentName = new ComponentName(context, ManualApplyWidgetProvider.class);
            int[] widgetIds = manager.getAppWidgetIds(componentName);
            for (int id : widgetIds) {
                updateSingleWidget(context, manager, id, state);
            }
            return;
        }
        updateSingleWidget(context, manager, widgetId, state);
    }

    private static void applyState(RemoteViews views, int state) {
        if (state == STATE_LOADING) {
            views.setViewVisibility(R.id.widget_icon, View.GONE);
            views.setViewVisibility(R.id.widget_state_icon, View.GONE);
            views.setViewVisibility(R.id.widget_progress, View.VISIBLE);
            return;
        }
        if (state == STATE_SUCCESS || state == STATE_FAIL) {
            views.setViewVisibility(R.id.widget_icon, View.GONE);
            views.setViewVisibility(R.id.widget_progress, View.GONE);
            views.setViewVisibility(R.id.widget_state_icon, View.VISIBLE);
            views.setImageViewResource(
                    R.id.widget_state_icon,
                    state == STATE_SUCCESS ? R.drawable.ic_widget_success : R.drawable.ic_widget_fail
            );
            return;
        }
        views.setViewVisibility(R.id.widget_progress, View.GONE);
        views.setViewVisibility(R.id.widget_state_icon, View.GONE);
        views.setViewVisibility(R.id.widget_icon, View.VISIBLE);
    }

    private static void sleepQuietly(long durationMs) {
        if (durationMs <= 0) {
            return;
        }
        try {
            Thread.sleep(durationMs);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    private static int pendingFlags() {
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return flags;
    }
}
