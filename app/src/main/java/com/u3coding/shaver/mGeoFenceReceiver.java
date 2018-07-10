package com.u3coding.shaver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.u3coding.shaver.service.ChangeConfigService;

/**
 * Created by u3-linux on 18-1-23.
 */

public class mGeoFenceReceiver extends BroadcastReceiver{
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction().equals("com.u3coding.geofence.broadcast")) {
            Log.i("geofen","staybroadcast");
            Intent mIntent = new Intent(context,ChangeConfigService.class);
            context.startService(mIntent);
        }
    }
}
