package com.u3coding.shaver.view;

import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Spinner;
import android.widget.TextView;

import com.u3coding.shaver.R;
import com.u3coding.shaver.db.CommandRepository;
import com.u3coding.shaver.db.MyPoint;
import com.u3coding.shaver.db.PointCommand;

public class ConfigPointActivity extends AppCompatActivity implements View.OnClickListener{

    private MyPoint point;
    private Spinner actionSp,autoLightSp,wifiSp,soundSp,shakeSp,btSp,gpsSp;
    private TextView lati,longti,name;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_config_point);
        point = (MyPoint) getIntent().getExtras().getSerializable("point");
        initSp();
        actionSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                PointCommand command = CommandRepository.getInstance(getApplication()).find(point.getPointname(),position);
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
        name.setText(point.getPointname());
        lati.setText("纬度:"+point.getLatitude());
        longti.setText("经度"+point.getLongtitude());
        actionSp.setSelection(0);
    }

    private void initSp() {
        name =  findViewById(R.id.name);
        lati =  findViewById(R.id.latitu);
        longti =  findViewById(R.id.longtitu);
        actionSp = findViewById(R.id.location_sp);
        gpsSp = findViewById(R.id.gps_sp);
        wifiSp = findViewById(R.id.wifi_sp);
        shakeSp = findViewById(R.id.shake_sp);
        soundSp = findViewById(R.id.sound_sp);
        btSp = findViewById(R.id.blueteeth_sp);
        autoLightSp = findViewById(R.id.auto_light_sp);
    }

    private void initView(PointCommand command){
        autoLightSp.setSelection(command.getAutolight());
        gpsSp.setSelection(command.getGps());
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
                        PointCommand command = CommandRepository.getInstance(getApplication()).find(point.getPointname(),actionSp.getSelectedItemPosition());
                        if (command == null) {
                            command = new PointCommand();
                            hasCommand = false;
                        }
                        command.setAutolight(autoLightSp.getSelectedItemPosition());
                        command.setSound(soundSp.getSelectedItemPosition());
                        command.setShake(shakeSp.getSelectedItemPosition());
                        command.setWifi(wifiSp.getSelectedItemPosition());
                        command.setGps(gpsSp.getSelectedItemPosition());
                        command.setBt(btSp.getSelectedItemPosition());
                        command.setPointname(point.getPointname());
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
