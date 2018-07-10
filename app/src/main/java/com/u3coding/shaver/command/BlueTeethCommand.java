package com.u3coding.shaver.command;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.provider.Settings;

import com.u3coding.shaver.db.PointCommand;

public class BlueTeethCommand extends BaseCommand {
    public BlueTeethCommand(PointCommand command, Context context) {
        super(command,context);
    }

    @Override
    public void setConfigName() {
        this.configName = BLUETEETH;
    }

    @Override
    public void open() {
        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        bluetoothAdapter.enable();
    }

    @Override
    public void close() {
        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        bluetoothAdapter.disable();
    }
}
