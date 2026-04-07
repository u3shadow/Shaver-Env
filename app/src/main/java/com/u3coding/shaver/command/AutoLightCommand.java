package com.u3coding.shaver.command;

import android.content.Context;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;

import com.u3coding.shaver.db.command.PointCommand;

public class AutoLightCommand extends BaseCommand {
    private static final String TAG = "AutoLightCommand";

    public AutoLightCommand(PointCommand command, Context context) {
        super(command,context);
    }

    @Override
    public void setConfigName() {
        this.configName = AUTOLIGHT;
    }

    @Override
    public void open() {
        applyBrightnessMode(Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC);
    }

    @Override
    public void close() {
        applyBrightnessMode(Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL);
    }

    private void applyBrightnessMode(int mode) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.System.canWrite(context)) {
            Log.w(TAG, "Skip auto-light change: WRITE_SETTINGS not granted");
            return;
        }
        try {
            boolean success = Settings.System.putInt(
                    context.getContentResolver(),
                    Settings.System.SCREEN_BRIGHTNESS_MODE,
                    mode
            );
            if (!success) {
                Log.w(TAG, "SCREEN_BRIGHTNESS_MODE write returned false, mode=" + mode);
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to change auto brightness mode", e);
        }
    }
}
