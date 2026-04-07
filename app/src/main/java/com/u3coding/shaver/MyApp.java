package com.u3coding.shaver;

import android.app.Application;

import com.facebook.stetho.Stetho;
import com.u3coding.shaver.service.FrontService;

public class MyApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        //gitlab test
        if (BuildConfig.BUILD_TYPE.equals("debug")) {
            Stetho.initialize(Stetho.newInitializerBuilder(this).enableDumpapp(Stetho.defaultDumperPluginsProvider(this)).enableWebKitInspector(Stetho.defaultInspectorModulesProvider(this)).build());
        }
        FrontService.start(getApplicationContext());

    }
}
