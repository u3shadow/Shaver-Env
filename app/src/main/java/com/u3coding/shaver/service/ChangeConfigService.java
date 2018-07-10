package com.u3coding.shaver.service;

import android.app.IntentService;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.support.annotation.Nullable;
import android.util.Log;

import com.amap.api.fence.GeoFence;
import com.amap.api.fence.GeoFenceClient;
import com.u3coding.shaver.command.AutoLightCommand;
import com.u3coding.shaver.command.BaseCommand;
import com.u3coding.shaver.command.BlueTeethCommand;
import com.u3coding.shaver.command.GPSCommand;
import com.u3coding.shaver.command.ShakeCommand;
import com.u3coding.shaver.command.SoundCommand;
import com.u3coding.shaver.command.WIFICommand;
import com.u3coding.shaver.db.CommandRepository;
import com.u3coding.shaver.db.PointCommand;

public class ChangeConfigService extends IntentService {
    private Bundle bundle;
    public ChangeConfigService(){
        super("ccs");
    }
    public ChangeConfigService(String name,Bundle bundle) {
        super(name);
    }

    @Override
    protected void onHandleIntent(@Nullable Intent intent) {
        Log.v("geofen","changeconfig");
        Bundle bundle = intent.getExtras();
        int status = bundle.getInt(GeoFence.BUNDLE_KEY_FENCESTATUS);
        String customId = bundle.getString(GeoFence.BUNDLE_KEY_CUSTOMID);
        CommandRepository repository = CommandRepository.getInstance(getApplication());
        int action = 0;
        switch (status) {
            case GeoFenceClient.GEOFENCE_IN:
                action = 0;
                break;
            case GeoFenceClient.GEOFENCE_OUT:
                action = 1;
                break;
            case GeoFenceClient.GEOFENCE_STAYED:
                action = 2;
                break;
        }
        PointCommand command = repository.find(customId,action);
        if (command != null) {
            changeSetting(command);
        }
    }

    private void changeSetting(PointCommand command) {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.System.canWrite(this)) {
                Intent mintent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
                mintent.setData(Uri.parse("package:" + getPackageName()));
                mintent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(mintent);
            } else {
                //有了权限，具体的动作
                Settings.System.putInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC);
                new AutoLightCommand(command,this).handle();
                new ShakeCommand(command,this).handle();
                new SoundCommand(command,this).handle();
                new WIFICommand(command,this).handle();
                new BlueTeethCommand(command,this).handle();
                new GPSCommand(command,this).handle();
            }
        }
    }

}
