package com.u3coding.shaver.view;

import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import com.u3coding.shaver.service.ConfigChangeRunner;
import com.u3coding.shaver.service.ManualApplyCoordinator;
import com.u3coding.shaver.service.ManualApplyNotification;

public class ManualApplyProxyActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        applyInvisibleWindow();
        runApplyThenFinish();
    }

    private void applyInvisibleWindow() {
        Window window = getWindow();
        if (window == null) {
            return;
        }
        window.setBackgroundDrawableResource(android.R.color.transparent);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
            View decorView = window.getDecorView();
            decorView.setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            );
        }
    }

    private void runApplyThenFinish() {
        final Activity activity = this;
        final android.content.Context appContext = getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                ConfigChangeRunner.ApplyResult result =
                        ManualApplyCoordinator.applyCurrentWifiStateWithRetry(appContext, 10, 500L);
                ManualApplyNotification.showResult(appContext, result);
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        finish();
                        overridePendingTransition(0, 0);
                    }
                });
            }
        }, "manual-apply-proxy").start();
    }
}
