package com.u3coding.shaver.view;

import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Spinner;
import android.widget.TextView;

import com.u3coding.shaver.R;
import com.u3coding.shaver.db.command.CommandRepository;
import com.u3coding.shaver.db.command.PointCommand;
import com.u3coding.shaver.db.wifi.Wifi;
import com.u3coding.shaver.db.wifi.Wifi;

public class ConfigWifiActivity extends AppCompatActivity implements View.OnClickListener{

    private Wifi wifi;
    private Spinner actionSp,autoLightSp,wifiSp,soundSp,shakeSp,btSp;
    private TextView lati,longti,name;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_config_point);
        wifi = (Wifi) getIntent().getExtras().getSerializable("wifi");
        initSp();
        actionSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                PointCommand command = CommandRepository.getInstance(getApplication()).find(wifi.getWifialias(),position,wifi.getWifiname());
                if (command != null){
                    initView(command);
                }else{
                    initView(new PointCommand());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        name.setText(wifi.getWifialias());
        actionSp.setSelection(0);
    }

    private void initSp() {
        name =  findViewById(R.id.name);
        lati =  findViewById(R.id.latitu);
        longti =  findViewById(R.id.longtitu);
        actionSp = findViewById(R.id.location_sp);
        wifiSp = findViewById(R.id.wifi_sp);
        shakeSp = findViewById(R.id.shake_sp);
        soundSp = findViewById(R.id.sound_sp);
        btSp = findViewById(R.id.blueteeth_sp);
        autoLightSp = findViewById(R.id.auto_light_sp);
    }

    private void initView(PointCommand command){
        autoLightSp.setSelection(command.getAutolight());
        wifiSp.setSelection(command.getWifi());
        shakeSp.setSelection(command.getShake());
        soundSp.setSelection(command.getSound());
        btSp.setSelection(command.getBt());
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()){
            case R.id.save_cm_bt:
                final int pos =  ((Spinner)findViewById(R.id.auto_light_sp)).getSelectedItemPosition();
                final int action =  ((Spinner)findViewById(R.id.location_sp)).getSelectedItemPosition();
                Thread thread = new Thread(new Runnable() {
                    @Override
                    public void run() {
                        boolean hasCommand = true;
                        PointCommand command = CommandRepository.getInstance(getApplication()).find(wifi.getWifiname(),actionSp.getSelectedItemPosition(),"");
                        if (command == null) {
                            command = new PointCommand();
                            hasCommand = false;
                        }
                        command.setAutolight(autoLightSp.getSelectedItemPosition());
                        command.setSound(soundSp.getSelectedItemPosition());
                        command.setShake(shakeSp.getSelectedItemPosition());
                        command.setWifi(wifiSp.getSelectedItemPosition());
                        command.setGps(0);
                        command.setBt(btSp.getSelectedItemPosition());
                        command.setWifissid(wifi.getWifiname());
                        command.setWifialias(wifi.getWifialias());
                        command.setAutolight(pos);
                        command.setAction(action);
                        if (!hasCommand) {
                            CommandRepository.getInstance(getApplication()).insert(command);
                        }else{
                            CommandRepository.getInstance(getApplication()).update(command);
                        }
                    }
                });
                thread.start();
                break;
        }
    }
}
