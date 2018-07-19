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
import com.u3coding.shaver.command.AutoLightCommand;
import com.u3coding.shaver.command.BlueTeethCommand;
import com.u3coding.shaver.command.ShakeCommand;
import com.u3coding.shaver.command.SoundCommand;
import com.u3coding.shaver.db.command.CommandRepository;
import com.u3coding.shaver.db.command.PointCommand;
import com.u3coding.shaver.db.wifi.WifiRepository;

public class ChangeConfigService extends IntentService {
    public static final String WIFI_STATE = "wifi state";
    public static final String WIFI_NAME = "wifi name";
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
        int status = bundle.getInt(WIFI_STATE);
        String wifiname = null;
        if (status == 0){
           wifiname =  intent.getStringExtra(WIFI_NAME);
        }else{
            wifiname = getSharedPreferences("wifi",0).getString("RECENT_WIFI","");
        }
        String wifialias = WifiRepository.getInstance(getApplication()).findname(wifiname);
        CommandRepository repository = CommandRepository.getInstance(getApplication());
        int action = status;
        PointCommand command = repository.find(wifiname,action,wifialias);
        if (command != null) {
            changeSetting(command);
            getSharedPreferences("wifi",0).edit().putString("RECENT_WIFI",wifiname).apply();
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
                new BlueTeethCommand(command,this).handle();
            }
        }
    }

}
