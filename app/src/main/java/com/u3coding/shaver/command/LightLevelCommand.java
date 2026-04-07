package com.u3coding.shaver.command;

import android.content.Context;
import android.os.Build;
import android.provider.Settings;

import com.u3coding.shaver.db.command.PointCommand;

public class LightLevelCommand extends BaseCommand {
    private final PointCommand command;

    public LightLevelCommand(PointCommand command, Context context) {
        super(command,context);
        this.command = command;
    }

    @Override
    public void setConfigName() {
        this.configName = LIGHTLEVEL;
    }

    @Override
    public void open() {
        // "open" is unused for level config; keep for compatibility.
    }

    @Override
    public void close() {
        applyBrightness();
    }

    private void applyBrightness() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.System.canWrite(context)) {
            return;
        }
        // If auto brightness is enabled in the same rule, do not force manual mode here.
        if (command.getAutolight() == 2) {
            return;
        }
        int level = Math.max(1, Math.min(command.getLightlevel(), 100));
        int brightness = Math.max(1, Math.min((int) (255f * (level / 100f)), 255));
        Settings.System.putInt(
                context.getContentResolver(),
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
        );
        Settings.System.putInt(
                context.getContentResolver(),
                Settings.System.SCREEN_BRIGHTNESS,
                brightness
        );
    }
}
