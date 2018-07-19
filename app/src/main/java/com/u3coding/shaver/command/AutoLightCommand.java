package com.u3coding.shaver.command;

import android.content.Context;
import android.provider.Settings;

import com.u3coding.shaver.db.command.PointCommand;

public class AutoLightCommand extends BaseCommand {
    public AutoLightCommand(PointCommand command, Context context) {
        super(command,context);
    }

    @Override
    public void setConfigName() {
        this.configName = AUTOLIGHT;
    }

    @Override
    public void open() {
        Settings.System.putInt(context.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC);
    }

    @Override
    public void close() {
        Settings.System.putInt(context.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL);
    }
}
