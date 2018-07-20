package com.u3coding.shaver.view;

import android.Manifest;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.u3coding.shaver.R;

public class SplashActivity extends AppCompatActivity implements View.OnClickListener {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        getPermission();
    }

    @Override
    protected void onResume() {
        super.onResume();
        getPermission();
    }

    private void getPermission() {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
           if (!Settings.System.canWrite(this)) {
               Intent mintent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
               mintent.setData(Uri.parse("package:" + getPackageName()));
               mintent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
               startActivity(mintent);
           } else{
               startActivity(new Intent(this,PointListActivity.class));
           }
        }else
        {
            startActivity(new Intent(this,PointListActivity.class));
        }
    }

    @Override
    public void onClick(View v) {
        startActivity(new Intent(this,PointListActivity.class));
    }
}
