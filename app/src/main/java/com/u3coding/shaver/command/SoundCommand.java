package com.u3coding.shaver.command;

import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Build;
import android.provider.Settings;

import com.u3coding.shaver.db.command.PointCommand;

public class SoundCommand extends BaseCommand {
    private final PointCommand command;

    public SoundCommand(PointCommand command, Context context) {
        super(command,context);
        this.command = command;
    }

    @Override
    public void setConfigName() {
        this.configName = SOUND;
    }

    @Override
    public void open() {
        NotificationManager notificationManager = (NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N
                && !notificationManager.isNotificationPolicyAccessGranted()) {
            Intent intent = new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
            context.getApplicationContext().startActivity(intent);
            return;
        }
        AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if (audio == null) {
            return;
        }
        audio.setRingerMode(AudioManager.RINGER_MODE_NORMAL);
        int percent = command.getSoundlevel() > 0 ? command.getSoundlevel() : 60;
        applyAllVolumes(audio, percent);
    }

    @Override
    public void close() {
         NotificationManager notificationManager = (NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N
                && !notificationManager.isNotificationPolicyAccessGranted()) {
            Intent intent = new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
            context.getApplicationContext().startActivity(intent);
            return;
        }
        AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if (audio == null) {
            return;
        }
        muteAllVolumes(audio);
        audio.setRingerMode(AudioManager.RINGER_MODE_SILENT);
    }

    private void applyAllVolumes(AudioManager audio, int percent) {
        int safePercent = Math.max(0, Math.min(percent, 100));
        setStreamVolumeByPercent(audio, AudioManager.STREAM_RING, safePercent);
        setStreamVolumeByPercent(audio, AudioManager.STREAM_NOTIFICATION, safePercent);
        setStreamVolumeByPercent(audio, AudioManager.STREAM_ALARM, safePercent);
        setStreamVolumeByPercent(audio, AudioManager.STREAM_MUSIC, safePercent);
    }

    private void muteAllVolumes(AudioManager audio) {
        audio.setStreamVolume(AudioManager.STREAM_RING, 0, 0);
        audio.setStreamVolume(AudioManager.STREAM_NOTIFICATION, 0, 0);
        audio.setStreamVolume(AudioManager.STREAM_ALARM, 0, 0);
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0);
    }

    private void setStreamVolumeByPercent(AudioManager audio, int stream, int percent) {
        int max = audio.getStreamMaxVolume(stream);
        int value = Math.round(max * (percent / 100f));
        audio.setStreamVolume(stream, value, 0);
    }
}
