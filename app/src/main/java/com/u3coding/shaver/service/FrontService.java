package com.u3coding.shaver.service;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

import com.u3coding.shaver.view.PointListActivity;

public class FrontService extends Service {
    public FrontService() {
    }

    @Override
    public IBinder onBind(Intent intent) {
        // TODO: Return the communication channel to the service.
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Intent notiIntent = new Intent(this, PointListActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this,0,
                notiIntent,0);
        Notification notification = new Notification.Builder(this).setContentIntent(pendingIntent).build();
        startForeground(1,notification);
        return super.onStartCommand(intent, flags, startId);
    }
}
