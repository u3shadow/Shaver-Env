package com.u3coding.shaver.service;

import android.app.IntentService;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.Log;

import com.u3coding.shaver.command.AutoLightCommand;
import com.u3coding.shaver.command.BlueTeethCommand;
import com.u3coding.shaver.command.LightLevelCommand;
import com.u3coding.shaver.command.ShakeCommand;
import com.u3coding.shaver.command.SoundCommand;
import com.u3coding.shaver.command.SoundLevelCommand;
import com.u3coding.shaver.db.command.CommandRepository;
import com.u3coding.shaver.db.command.PointCommand;
import com.u3coding.shaver.db.wifi.WifiRepository;

public class ChangeConfigService extends IntentService {
    public static final String WIFI_STATE = "wifi state";
    public static final String WIFI_NAME = "wifi name";
    private static final int CONNECT = 0;
    private Bundle bundle;
    public ChangeConfigService(){
        super("ccs");
    }
    public ChangeConfigService(String name,Bundle bundle) {
        super(name);
    }

    @Override
    protected void onHandleIntent(@Nullable Intent intent) {
        Log.v("changeservice","changeconfig");
        Bundle bundle = intent.getExtras();
        int status = bundle.getInt(WIFI_STATE);
        String wifiname = getWifiName(intent, status);
        String wifialias = WifiRepository.getInstance(getApplication()).findname(wifiname);
        applyChange(status, wifiname, wifialias);
    }

    private void applyChange(int status, String wifiname, String wifialias) {
        CommandRepository repository = CommandRepository.getInstance(getApplication());
        PointCommand command = repository.find(wifiname,status,wifialias);
        if (command != null) {
            change(command);
            FrontService.updateStatus(getApplicationContext(), wifialias, wifiname, status);
            getSharedPreferences("wifi",0).edit().putString("RECENT_WIFI",wifiname).apply();
        }
    }

    private String getWifiName(@NonNull Intent intent, int status) {
        String wifiname;
        if (status == CONNECT){
           wifiname =  intent.getStringExtra(WIFI_NAME);
        }else{
            wifiname = getSharedPreferences("wifi",0).getString("RECENT_WIFI","");
        }
        return wifiname;
    }

    private void change(PointCommand command) {
                new AutoLightCommand(command,this).handle();
                new ShakeCommand(command,this).handle();
                new SoundCommand(command,this).handle();
                new BlueTeethCommand(command,this).handle();
                new SoundLevelCommand(command,this).handle();
                new LightLevelCommand(command,this).handle();
    }

}
