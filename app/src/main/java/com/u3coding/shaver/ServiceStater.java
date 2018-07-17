package com.u3coding.shaver;

import android.content.Context;
import android.content.Intent;


public class ServiceStater {
    private  static ServiceStater INSTANCE;
    private Intent intent;
    private Context context;
    private boolean start = false;

    private ServiceStater(){
    }
    public static ServiceStater getInstance() {
        if (INSTANCE == null){
            INSTANCE = new ServiceStater();
        }
        return INSTANCE;
    }
    public void startService(Context context,Intent intent){
        this.intent = intent;
        //TODO-防抖动启动service
    }
}
