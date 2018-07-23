package com.u3coding.shaver.command;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;

import com.u3coding.shaver.db.command.PointCommand;

import io.reactivex.internal.operators.completable.CompletableAmb;

public class LightLevelCommand extends BaseCommand {
    private PointCommand command;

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

    }

    @Override
    public void close() {
        int lightlevel = (int) (255*((float)command.getLightlevel()/100));
android.provider.Settings.System.putInt(context.getContentResolver(),
                android.provider.Settings.System.SCREEN_BRIGHTNESS,lightlevel);
    }
}
