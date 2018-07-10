package com.u3coding.shaver.view;

import android.Manifest;
import android.content.Intent;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.tbruyelle.rxpermissions2.RxPermissions;
import com.u3coding.shaver.R;

public class SplashActivity extends AppCompatActivity implements View.OnClickListener {

    private RxPermissions rxPermissions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        rxPermissions = new RxPermissions(this);
    }

    @Override
    public void onClick(View v) {
        rxPermissions
                .request(Manifest.permission.WRITE_SETTINGS,
                        Manifest.permission.BLUETOOTH_ADMIN,
                        Manifest.permission.BLUETOOTH,
                        Manifest.permission.ACCESS_NOTIFICATION_POLICY)
                .subscribe(granted -> {
                    if (granted) {
                        // All requested permissions are granted
                        Intent mIntent = new Intent(this,PointListActivity.class);
                        startActivity(mIntent);
                    } else {
                        // At least one permission is denied
                        Toast.makeText(this,"请授权",Toast.LENGTH_LONG).show();
                    }
                });
    }
}
