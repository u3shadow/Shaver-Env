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
        Log.v("geofen","autolight");
        Bundle bundle = intent.getExtras();
        int status = bundle.getInt(GeoFence.BUNDLE_KEY_FENCESTATUS);
        String customId = bundle.getString(GeoFence.BUNDLE_KEY_CUSTOMID);

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.System.canWrite(this)) {
                Intent mintent = new Intent(android.provider.Settings.ACTION_MANAGE_WRITE_SETTINGS);
                mintent.setData(Uri.parse("package:" + getPackageName()));
                mintent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(mintent);
            } else {
                //有了权限，具体的动作
                Settings.System.putInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC);
            }
        }
    }

}
