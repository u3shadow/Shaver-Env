package com.u3coding.shaver.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.u3coding.shaver.service.ConfigChangeRunner;
import com.u3coding.shaver.service.ManualApplyCoordinator;
import com.u3coding.shaver.service.ManualApplyNotification;

public class ManualApplyReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !ManualApplyCoordinator.ACTION_MANUAL_APPLY.equals(intent.getAction())) {
            return;
        }
        final PendingResult pendingResult = goAsync();
        final Context appContext = context.getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    ConfigChangeRunner.ApplyResult result =
                            ManualApplyCoordinator.applyCurrentWifiStateWithRetry(appContext, 10, 500L);
                    ManualApplyNotification.showResult(appContext, result);
                } finally {
                    pendingResult.finish();
                }
            }
        }, "manual-apply-receiver").start();
    }
}
