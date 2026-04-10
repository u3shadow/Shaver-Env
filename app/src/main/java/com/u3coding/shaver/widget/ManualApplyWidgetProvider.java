package com.u3coding.shaver.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.widget.RemoteViews;

import com.u3coding.shaver.R;
import com.u3coding.shaver.receiver.ManualApplyReceiver;
import com.u3coding.shaver.service.ManualApplyCoordinator;

public class ManualApplyWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, appWidgetId);
        }
    }

    public static void refreshAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        ComponentName componentName = new ComponentName(context, ManualApplyWidgetProvider.class);
        int[] widgetIds = manager.getAppWidgetIds(componentName);
        for (int widgetId : widgetIds) {
            updateSingleWidget(context, manager, widgetId);
        }
    }

    private static void updateSingleWidget(Context context, AppWidgetManager manager, int widgetId) {
        RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.widget_manual_apply);
        Intent intent = new Intent(context, ManualApplyReceiver.class);
        intent.setAction(ManualApplyCoordinator.ACTION_MANUAL_APPLY);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                widgetId,
                intent,
                pendingFlags()
        );
        remoteViews.setOnClickPendingIntent(R.id.widget_root, pendingIntent);
        manager.updateAppWidget(widgetId, remoteViews);
    }

    private static int pendingFlags() {
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return flags;
    }
}
