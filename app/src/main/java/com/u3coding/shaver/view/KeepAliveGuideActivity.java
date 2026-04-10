package com.u3coding.shaver.view;

import android.app.NotificationManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.support.v4.app.NotificationManagerCompat;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.u3coding.shaver.R;

public class KeepAliveGuideActivity extends AppCompatActivity implements View.OnClickListener {
    public static final String APP_STATE_PREFS = "app_state";
    public static final String KEY_KEEP_ALIVE_DONE = "keep_alive_done";

    private TextView writeStatus;
    private TextView dndStatus;
    private TextView batteryStatus;
    private TextView autoStartStatus;
    private TextView notificationStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_keep_alive_guide);
        writeStatus = findViewById(R.id.status_write_settings);
        dndStatus = findViewById(R.id.status_dnd);
        batteryStatus = findViewById(R.id.status_battery);
        autoStartStatus = findViewById(R.id.status_auto_start);
        notificationStatus = findViewById(R.id.status_notification);

        bindClick(R.id.btn_open_write_settings);
        bindClick(R.id.btn_open_dnd);
        bindClick(R.id.btn_open_battery);
        bindClick(R.id.btn_open_auto_start);
        bindClick(R.id.btn_keep_alive_done);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_open_write_settings) {
            openWriteSettings();
            return;
        }
        if (id == R.id.btn_open_dnd) {
            openDndSettings();
            return;
        }
        if (id == R.id.btn_open_battery) {
            openBatterySettings();
            return;
        }
        if (id == R.id.btn_open_auto_start) {
            openAutoStartSettings();
            return;
        }
        if (id == R.id.btn_keep_alive_done) {
            getSharedPreferences(APP_STATE_PREFS, MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_KEEP_ALIVE_DONE, true)
                    .apply();
            setResult(RESULT_OK);
            finish();
        }
    }

    private void bindClick(int viewId) {
        Button button = findViewById(viewId);
        button.setOnClickListener(this);
    }

    private void refreshStatus() {
        writeStatus.setText(statusText(canWriteSystem()));
        dndStatus.setText(statusText(hasDndPermission()));
        batteryStatus.setText(statusText(isBatteryOptimizationIgnored()));
        notificationStatus.setText(statusText(NotificationManagerCompat.from(this).areNotificationsEnabled()));
        autoStartStatus.setText(getString(R.string.keep_alive_manual_check));
    }

    private boolean canWriteSystem() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.System.canWrite(this);
    }

    private boolean hasDndPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            return true;
        }
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        return manager != null && manager.isNotificationPolicyAccessGranted();
    }

    private boolean isBatteryOptimizationIgnored() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return true;
        }
        PowerManager powerManager = (PowerManager) getSystemService(POWER_SERVICE);
        return powerManager != null && powerManager.isIgnoringBatteryOptimizations(getPackageName());
    }

    private void openWriteSettings() {
        Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
        intent.setData(Uri.parse("package:" + getPackageName()));
        startIntentSafely(intent);
    }

    private void openDndSettings() {
        Intent intent = new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
        startIntentSafely(intent);
    }

    private void openBatterySettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            intent.setData(Uri.parse("package:" + getPackageName()));
            if (startIntentSafely(intent)) {
                return;
            }
        }
        startIntentSafely(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
    }

    private void openAutoStartSettings() {
        Intent intent = new Intent();
        intent.setComponent(new ComponentName(
                "com.coloros.safecenter",
                "com.coloros.safecenter.permission.startup.StartupAppListActivity"
        ));
        if (startIntentSafely(intent)) {
            return;
        }
        intent = new Intent();
        intent.setComponent(new ComponentName(
                "com.oppo.safe",
                "com.oppo.safe.permission.startup.StartupAppListActivity"
        ));
        if (startIntentSafely(intent)) {
            return;
        }
        intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.parse("package:" + getPackageName()));
        startIntentSafely(intent);
    }

    private boolean startIntentSafely(Intent intent) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(intent);
            return true;
        } catch (ActivityNotFoundException e) {
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private String statusText(boolean enabled) {
        return getString(enabled ? R.string.keep_alive_status_ok : R.string.keep_alive_status_missing);
    }
}
