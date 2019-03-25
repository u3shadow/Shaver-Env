package com.u3coding.shaver.view;

import android.Manifest;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.provider.Settings;
import android.support.v4.view.ViewPager;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.u3coding.shaver.R;
import com.u3coding.shaver.ServiceStater;
import com.u3coding.shaver.WifiStateRecevier;
import com.u3coding.shaver.service.ChangeConfigService;

import static com.u3coding.shaver.service.ChangeConfigService.WIFI_NAME;
import static com.u3coding.shaver.service.ChangeConfigService.WIFI_STATE;

public class SplashActivity extends AppCompatActivity implements View.OnClickListener {


    private ViewPager pager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        NotificationManager notificationManager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                && !notificationManager.isNotificationPolicyAccessGranted()) {

            Intent intent = new Intent(
                    android.provider.Settings
                            .ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);

            startActivity(intent);
            Toast.makeText(this,R.string.not_distrubt_permission,Toast.LENGTH_LONG).show();
        }

    }

    @Override
    protected void onResume() {
        super.onResume();
        checkPermission(false);
    }

    private void checkPermission(boolean isClick) {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
           if (!Settings.System.canWrite(this)) {
               if (isClick) {
                   Intent mintent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
                   mintent.setData(Uri.parse("package:" + getPackageName()));
                   mintent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                   startActivity(mintent);
               }
           } else{
               sendCommand();
           }
        }
    }

    private void sendCommand() {
        if (!isWifi()){
            disconnectWifiCommand();
        }else{
         connectWifiCommand();
     }
        startActivity(new Intent(this,PointListActivity.class));
        finish();
    }

    private void connectWifiCommand() {
        Intent mIntent = new Intent(this,ChangeConfigService.class);
        mIntent.putExtra(WIFI_STATE,0);
        WifiManager wifiManager = (WifiManager)getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        WifiInfo wifiInfo = wifiManager.getConnectionInfo();
        mIntent.putExtra(WIFI_NAME,wifiInfo.getSSID());
        ServiceStater.getInstance().startService(this,mIntent);
    }
    private void disconnectWifiCommand() {
        Intent mIntent = new Intent(this,ChangeConfigService.class);
        mIntent.putExtra(WIFI_STATE,1);
        ServiceStater.getInstance().startService(this,mIntent);
    }

    @Override
    public void onClick(View v) {
        checkPermission(true);
    }
    public boolean isWifi(){
        ConnectivityManager connectivityManager = (ConnectivityManager)this.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo wifiNetworkInfo = connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
        if(wifiNetworkInfo.isConnected())
        {
            return true ;
        }
        return false ;
    }
}
