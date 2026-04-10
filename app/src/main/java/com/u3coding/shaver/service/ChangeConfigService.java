package com.u3coding.shaver.service;

import android.app.IntentService;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.util.Log;

public class ChangeConfigService extends IntentService {
    public static final String WIFI_STATE = "wifi state";
    public static final String WIFI_NAME = "wifi name";
    public ChangeConfigService(){
        super("ccs");
    }
    public ChangeConfigService(String name,Bundle bundle) {
        super(name);
    }

    @Override
    protected void onHandleIntent(@Nullable Intent intent) {
        Log.v("changeservice","changeconfig");
        if (intent == null || intent.getExtras() == null) {
            return;
        }
        Bundle bundle = intent.getExtras();
        int status = bundle.getInt(WIFI_STATE);
        String wifiName = intent.getStringExtra(WIFI_NAME);
        ConfigChangeRunner.apply(this, status, wifiName);
    }

}
