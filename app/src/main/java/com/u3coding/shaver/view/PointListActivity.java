package com.u3coding.shaver.view;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.FragmentManager;
import android.Manifest;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.BroadcastReceiver;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.AsyncTask;
import android.os.Build;
import android.support.v4.app.ActivityCompat;
import android.support.v4.app.Fragment;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.u3coding.shaver.R;
import com.u3coding.shaver.db.point.MyPoint;
import com.u3coding.shaver.db.point.PointRepository;
import com.u3coding.shaver.db.wifi.Wifi;
import com.u3coding.shaver.db.wifi.WifiRepository;
import com.u3coding.shaver.service.ManualApplyCoordinator;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;


public class PointListActivity extends AppCompatActivity implements MyPointFragment.OnListFragmentInteractionListener,View.OnClickListener{

    private static final int LIMITNUM = 200;
    private static final int REQUEST_WIFI_PERMISSION = 1001;
    private FrameLayout container;
    private BroadcastReceiver wifiChangeReceiver;
    private boolean wifiReceiverRegistered = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_point);
        getSupportActionBar().setTitle(getString(R.string.list));
        container = (FrameLayout) findViewById(R.id.frag_container);
    }

    @Override
    protected void onResume() {
        super.onResume();
        ManualApplyCoordinator.triggerAsync(getApplicationContext());
        getSupportFragmentManager().beginTransaction().replace(R.id.frag_container,new MyPointFragment()).commit();
    }

    @Override
    protected void onStart() {
        super.onStart();
        registerWifiChangeReceiverIfNeeded();
    }

    @Override
    protected void onStop() {
        super.onStop();
        unregisterWifiChangeReceiverIfNeeded();
    }

    @Override
    public void onListFragmentInteraction(MyPoint item) {

    }

    private void registerWifiChangeReceiverIfNeeded() {
        if (wifiReceiverRegistered) {
            return;
        }
        wifiChangeReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                ManualApplyCoordinator.triggerAsync(getApplicationContext());
            }
        };
        IntentFilter filter = new IntentFilter();
        filter.addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION);
        filter.addAction(WifiManager.WIFI_STATE_CHANGED_ACTION);
        registerReceiver(wifiChangeReceiver, filter);
        wifiReceiverRegistered = true;
    }

    private void unregisterWifiChangeReceiverIfNeeded() {
        if (!wifiReceiverRegistered || wifiChangeReceiver == null) {
            return;
        }
        try {
            unregisterReceiver(wifiChangeReceiver);
        } catch (Exception ignore) {
        }
        wifiReceiverRegistered = false;
        wifiChangeReceiver = null;
    }
    public void launchAppDetail(String appPkg, String marketPkg) {
        final String appPackageName = getString(R.string.vippackage);
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + appPackageName)));
        } catch (android.content.ActivityNotFoundException anfe) {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("http://play.google.com/store/apps/details?id=" + appPackageName)));
        }
    }
    public static boolean isApplicationAvilible(Context context) {
        PackageManager packageManager = context.getPackageManager();// 获取packagemanager
        List<PackageInfo> pinfo = packageManager.getInstalledPackages(0);// 获取所有已安装程序的包信息
        if (pinfo != null) {
            for (int i = 0; i < pinfo.size(); i++) {
                String pn = pinfo.get(i).packageName;
                if (context.getString(R.string.vippackage).equals(pn)) {
                    return true;
                }
            }
        }
        return false;
    }
    @Override
    public void onClick(View v) {
        switch (v.getId()){
            case R.id.add_bt:
                addWifiWithPermission();
               // judgeLimit();
                break;
                default:break;
        }
    }

    private void judgeLimit() {
        int count = getSharedPreferences("wifi",0).getInt("wificount",0);
        if (count >= LIMITNUM){
            if(!isApplicationAvilible(this)) {
                Toast.makeText(this, R.string.vip_limit, Toast.LENGTH_LONG).show();
                launchAppDetail(getString(R.string.vippackage), getString(R.string.vippackage));
            }else{
                AddWifi();
            }
        }else {
            AddWifi();
        }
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
    EditText editText;
    public void AddWifi(){
        String ssid;
        WifiManager my_wifiManager = ((WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE));
        assert my_wifiManager != null;
        WifiInfo wifiInfo = my_wifiManager.getConnectionInfo();
        ssid = wifiInfo.getSSID();
        int networkId = wifiInfo.getNetworkId();
        List<WifiConfiguration> configuredNetworks = my_wifiManager.getConfiguredNetworks();
        for (WifiConfiguration wifiConfiguration:configuredNetworks){
            if (wifiConfiguration.networkId==networkId){
                ssid=wifiConfiguration.SSID;
                break;
            }
        }
        if (!isWifi()){
            Toast.makeText(this, R.string.please_connect_wifi,Toast.LENGTH_LONG).show();
            return;
        }
        showSaveDialog(ssid);
    }

    private void addWifiWithPermission() {
        if (hasWifiReadPermission()) {
            AddWifi();
            return;
        }
        requestWifiReadPermission();
    }

    private boolean hasWifiReadPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= 33) {
            return ContextCompat.checkSelfPermission(this, "android.permission.NEARBY_WIFI_DEVICES")
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    private void requestWifiReadPermission() {
        List<String> permissions = new ArrayList<>();
        permissions.add(Manifest.permission.ACCESS_FINE_LOCATION);
        if (Build.VERSION.SDK_INT >= 33) {
            permissions.add("android.permission.NEARBY_WIFI_DEVICES");
        }
        ActivityCompat.requestPermissions(
                this,
                permissions.toArray(new String[0]),
                REQUEST_WIFI_PERMISSION
        );
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQUEST_WIFI_PERMISSION) {
            return;
        }
        for (int grantResult : grantResults) {
            if (grantResult != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Please grant location permission to identify current Wi-Fi", Toast.LENGTH_LONG).show();
                return;
            }
        }
        AddWifi();
    }

    private void showSaveDialog(String ssid) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        final View layout = View.inflate(this, R.layout.location_layout,
                null);
        builder.setTitle(getString(R.string.save_wifi)+ssid+"")
                .setView(layout)
                .setPositiveButton(R.string.save, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        editText = layout.findViewById(R.id.name_et);
                        if (editText != null&&editText.getText() != null) {
                            String name = editText.getText().toString();
                            mytask task = new mytask(PointListActivity.this,name,ssid);
                            task.execute();
                        }else{
                            Toast.makeText(PointListActivity.this, R.string.name_not_null,Toast.LENGTH_LONG).show();
                        }
                    }
                }).setNegativeButton(R.string.cancel_save, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        }).show();
    }

    class mytask extends AsyncTask<Void, Void, Void> {
        private String name;
        private Activity activity;
        private String ssid;
        private boolean duplicate = false;
        mytask(Activity activity, String name,String ssid){
            this.name= name;
            this.ssid = ssid;
            this.activity = activity;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            WifiRepository repository = WifiRepository.getInstance(getApplication());
            Wifi wifi = new Wifi();
            wifi.setWifiname(ssid);
            wifi.setWifialias(name);
            if(repository.find(name,ssid) > 0){
                duplicate = true;
            }
            if (!duplicate) {
                repository.insert(wifi);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            if (duplicate){
                Toast.makeText(activity, R.string.name_or_wifi_conflict,Toast.LENGTH_LONG).show();
            }else{
                int count = getSharedPreferences("wifi",0).getInt("wificount",0);
                count++;
                getSharedPreferences("wifi",0).edit().putInt("wificount",count).apply();
            }
            getSupportFragmentManager().beginTransaction().replace(R.id.frag_container,new MyPointFragment()).commit();
        }
    }
}
