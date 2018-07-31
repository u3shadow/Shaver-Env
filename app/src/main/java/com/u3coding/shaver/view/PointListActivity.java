package com.u3coding.shaver.view;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.FragmentManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.AsyncTask;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.u3coding.shaver.R;
import com.u3coding.shaver.db.point.MyPoint;
import com.u3coding.shaver.db.point.PointRepository;
import com.u3coding.shaver.db.wifi.Wifi;
import com.u3coding.shaver.db.wifi.WifiRepository;


public class PointListActivity extends AppCompatActivity implements MyPointFragment.OnListFragmentInteractionListener,View.OnClickListener{

    private LinearLayout container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_point);
        getSupportActionBar().setTitle(getString(R.string.list));
        container = findViewById(R.id.frag_container);
    }

    @Override
    protected void onResume() {
        super.onResume();
        getSupportFragmentManager().beginTransaction().replace(R.id.frag_container,new MyPointFragment()).commit();
    }

    @Override
    public void onListFragmentInteraction(MyPoint item) {

    }

    @Override
    public void onClick(View v) {
        switch (v.getId()){
            case R.id.add_bt:
                int count = getSharedPreferences("wifi",0).getInt("wificount",0);
                if (count >= 2){
                    Toast.makeText(this,"环境数已达上限，请购买完整版",Toast.LENGTH_LONG).show();
                }else {
                    AddWifi();
                }
                break;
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
             WifiManager wifiManager = (WifiManager)getApplicationContext().getSystemService(Context.WIFI_SERVICE);
                WifiInfo wifiInfo = wifiManager.getConnectionInfo();
                String ssid = wifiInfo.getSSID();
                if (!isWifi()){
                    Toast.makeText(this,"请先连接WIFI",Toast.LENGTH_LONG).show();
                    return;
                }
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            final View layout = View.inflate(this, R.layout.location_layout,
                    null);
            builder.setTitle("保存当前WIFI:"+ssid+"")
                    .setView(layout)
                    .setPositiveButton("保存", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            editText = layout.findViewById(R.id.name_et);
                            if (editText != null&&editText.getText() != null) {
                                String name = editText.getText().toString();
                                mytask task = new mytask(PointListActivity.this,name,ssid);
                                task.execute();
                            }else{
                                Toast.makeText(PointListActivity.this,"名称不能为空",Toast.LENGTH_LONG).show();
                            }
                        }
                    }).setNegativeButton("取消", new DialogInterface.OnClickListener() {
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
        public mytask(Activity activity, String name,String ssid){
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
                Toast.makeText(activity,"名称或者wifi名已存在",Toast.LENGTH_LONG).show();
            }else{

                int count = getSharedPreferences("wifi",0).getInt("wificount",0);
                count++;
                getSharedPreferences("wifi",0).edit().putInt("wificount",count);
            }
            getSupportFragmentManager().beginTransaction().replace(R.id.frag_container,new MyPointFragment()).commit();
        }
    }
}
