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
        audioManager.setStreamVolume(AudioManager.STREAM_RING,command.getSoundlevel(),AudioManager.FLAG_PLAY_SOUND);
        setScreenBrightness(255.0F);
    }
    private void setScreenBrightness(float value) {
        Window mWindow = getWindow();
        WindowManager.LayoutParams mParams = mWindow.getAttributes();
        float f = value / 255.0F;
        mParams.screenBrightness = f;
        mWindow.setAttributes(mParams);

        // 保存设置的屏幕亮度值
        Settings.System.putInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, (int) value);
    }
}
