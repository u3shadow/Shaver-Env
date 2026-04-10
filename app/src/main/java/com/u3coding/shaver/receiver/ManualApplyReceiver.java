package com.u3coding.shaver.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.u3coding.shaver.service.ManualApplyCoordinator;

public class ManualApplyReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !ManualApplyCoordinator.ACTION_MANUAL_APPLY.equals(intent.getAction())) {
            return;
        }
        ManualApplyCoordinator.triggerAsync(context.getApplicationContext());
    }
}
