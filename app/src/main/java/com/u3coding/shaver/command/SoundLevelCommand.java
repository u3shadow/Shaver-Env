package com.u3coding.shaver.command;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.media.AudioManager;
import android.provider.Settings;
import android.view.Window;
import android.view.WindowManager;

import com.u3coding.shaver.db.command.PointCommand;

public class SoundLevelCommand extends BaseCommand {
    private PointCommand command;
    public SoundLevelCommand(PointCommand command, Context context) {
        super(command,context);
        this.command = command;
    }

    @Override
    public void setConfigName() {
        this.configName = SOUNDLEVEL;
    }

    @Override
    public void open() {

    }

    @Override
    public void close() {
            AudioManager audioManager =
                (AudioManager)context.getSystemService(Context.AUDIO_SERVICE);
        int soundlevel = (int) (audioManager.getStreamMaxVolume(AudioManager.STREAM_RING)*((float)command.getSoundlevel()/100));
        audioManager.setStreamVolume(AudioManager.STREAM_RING,soundlevel,AudioManager.FLAG_PLAY_SOUND);
    }

}
