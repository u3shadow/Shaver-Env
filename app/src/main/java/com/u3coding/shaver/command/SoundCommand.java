package com.u3coding.shaver.command;

import android.content.Context;
import android.media.AudioManager;
import android.provider.Settings;

import com.u3coding.shaver.db.PointCommand;

public class SoundCommand extends BaseCommand {
    public SoundCommand(PointCommand command, Context context) {
        super(command,context);
    }

    @Override
    public void setConfigName() {
        this.configName = SOUND;
    }

    @Override
    public void open() {
        AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        audio.setRingerMode(AudioManager.RINGER_MODE_NORMAL);
    }

    @Override
    public void close() {
        AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        audio.setRingerMode(AudioManager.RINGER_MODE_SILENT);
    }
}
