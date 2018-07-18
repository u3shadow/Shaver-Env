package com.u3coding.shaver;

import android.app.Application;
import android.content.Intent;

import com.facebook.stetho.Stetho;
import com.u3coding.shaver.db.MyPoint;
import com.u3coding.shaver.db.PointRepository;
import com.u3coding.shaver.service.FrontService;
import com.u3coding.shaver.utils.GeoFenUtil;

import java.util.List;

public class MyApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        Stetho.initialize( Stetho.newInitializerBuilder(this) .enableDumpapp(Stetho.defaultDumperPluginsProvider(this)) .enableWebKitInspector(Stetho.defaultInspectorModulesProvider(this)) .build());
        startService(new Intent(this, FrontService.class));

    }
}
