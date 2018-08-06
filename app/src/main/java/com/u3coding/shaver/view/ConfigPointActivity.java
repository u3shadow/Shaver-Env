package com.u3coding.shaver.view;

import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.u3coding.shaver.R;
import com.u3coding.shaver.db.command.CommandRepository;
import com.u3coding.shaver.db.command.PointCommand;
import com.u3coding.shaver.db.wifi.Wifi;

public class ConfigPointActivity extends AppCompatActivity implements View.OnClickListener{

    private Wifi wifi;
    private Spinner actionSp,autoLightSp,soundSp,shakeSp,btSp,soundlevelsp,lightlevelsp;
    private SeekBar soundlevelSb,lightlevelSb;
    private TextView name;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_config_point);
        wifi = (Wifi) getIntent().getExtras().getSerializable("wifi");
        initSp();
        actionSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                PointCommand command = CommandRepository.getInstance(getApplication()).find(wifi.getWifiname(),position,wifi.getWifialias());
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
        actionSp = findViewById(R.id.action_sp);
        shakeSp = findViewById(R.id.shake_sp);
        soundSp = findViewById(R.id.sound_sp);
        btSp = findViewById(R.id.blueteeth_sp);
        autoLightSp = findViewById(R.id.auto_light_sp);
    }

    private void initView(PointCommand command){
        autoLightSp.setSelection(command.getAutolight());
        shakeSp.setSelection(command.getShake());
        soundSp.setSelection(command.getSound());
        btSp.setSelection(command.getBt());
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()){
            case R.id.save_cm_bt:
                final int pos =  ((Spinner)findViewById(R.id.auto_light_sp)).getSelectedItemPosition();
                final int action =  ((Spinner)findViewById(R.id.action_sp)).getSelectedItemPosition();
                Thread thread = new Thread(new Runnable() {
                    @Override
                    public void run() {
                        boolean hasCommand = true;
                        PointCommand command = CommandRepository.getInstance(getApplication()).find(wifi.getWifiname(),actionSp.getSelectedItemPosition(),wifi.getWifialias());
                        if (command == null) {
                            command = new PointCommand();
                            hasCommand = false;
                        }
                        command.setWifialias(wifi.getWifialias());
                        command.setWifissid(wifi.getWifiname());
                        command.setAutolight(autoLightSp.getSelectedItemPosition());
                        command.setSound(soundSp.getSelectedItemPosition());
                        command.setShake(shakeSp.getSelectedItemPosition());
                        command.setGps(0);
                        command.setBt(btSp.getSelectedItemPosition());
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
