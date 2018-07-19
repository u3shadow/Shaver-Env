package com.u3coding.shaver.command;

import android.content.Context;
import android.media.AudioManager;

import com.u3coding.shaver.db.command.PointCommand;

public class ShakeCommand extends BaseCommand {
    public ShakeCommand(PointCommand command, Context context) {
        super(command,context);
    }

    @Override
    public void setConfigName() {
        this.configName = SHAKE;
    }

    @Override
    public void open() {
        AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        audio.setRingerMode(AudioManager.RINGER_MODE_VIBRATE);
    }

    @Override
    public void close() {
        AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        audio.setRingerMode(AudioManager.RINGER_MODE_NORMAL);

    }
}
