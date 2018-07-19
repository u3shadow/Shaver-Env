package com.u3coding.shaver;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import java.util.concurrent.TimeUnit;

import io.reactivex.Observable;
import io.reactivex.ObservableEmitter;
import io.reactivex.ObservableOnSubscribe;
import io.reactivex.Observer;
import io.reactivex.disposables.Disposable;


public class ServiceStater {
    private  static ServiceStater INSTANCE;
    private Intent intent;
    Observable observable;
    private Context context;
    private boolean start = false;

    private ServiceStater(){
        observable = Observable.create(new ObservableOnSubscribe<Intent>() {
            @Override
            public void subscribe(ObservableEmitter<Intent> e) throws Exception {
            e.onNext(intent);
            }
        });
    }
    public static ServiceStater getInstance() {
        if (INSTANCE == null){
            INSTANCE = new ServiceStater();
        }
        return INSTANCE;
    }
    public void startService(Context context,Intent intent){
        this.intent = intent;
        observable.debounce(1, TimeUnit.SECONDS)
                .subscribe(new Observer<Intent>() {
                    @Override
                    public void onSubscribe(Disposable d) {

                    }

                    @Override
                    public void onNext(Intent intent) {
                        Log.v("wifistate","startservice");
                        context.startService(intent);
                    }

                    @Override
                    public void onError(Throwable e) {

                    }

                    @Override
                    public void onComplete() {

                    }
                });
    }
}
