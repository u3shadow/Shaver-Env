package com.u3coding.shaver.view;

import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.u3coding.shaver.R;
import com.u3coding.shaver.db.command.CommandRepository;
import com.u3coding.shaver.db.command.PointCommand;
import com.u3coding.shaver.db.wifi.Wifi;
import com.u3coding.shaver.db.wifi.WifiRepository;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class ConfigWifiActivity extends AppCompatActivity implements View.OnClickListener{

    private Wifi wifi;
    private Spinner actionSp,autoLightSp,soundSp,shakeSp,btSp,soundlevelsp,lightlevelsp;
    private SeekBar soundlevelSb,lightlevelSb;
    private Button save,delete;
    private TextView name;
    ThreadPoolExecutor executor;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_config_point);
        try {
            getSupportActionBar().setTitle(getString(R.string.config));
            wifi = (Wifi) getIntent().getExtras().getSerializable("wifi");
            initView();
            executor = new ThreadPoolExecutor(1, 1,
                    0L, TimeUnit.MILLISECONDS,
                    new LinkedBlockingQueue<>());
        }catch (Exception e){
            e.printStackTrace();
        }
    }
    private void initView() {
        name =  findViewById(R.id.name);
        actionSp = findViewById(R.id.action_sp);
        shakeSp = findViewById(R.id.shake_sp);
        soundSp = findViewById(R.id.sound_sp);
        btSp = findViewById(R.id.blueteeth_sp);
        autoLightSp = findViewById(R.id.auto_light_sp);
        soundlevelsp = findViewById(R.id.sound_level_sp);
        lightlevelsp = findViewById(R.id.light_level_sp);
        soundlevelSb = findViewById(R.id.sound_level_sb);
        lightlevelSb = findViewById(R.id.light_level_sb);
        save = findViewById(R.id.save_cm_bt);
        delete = findViewById(R.id.delete);
        name.setText(wifi.getWifialias());
        save.setOnClickListener(this);
        delete.setOnClickListener(this);
          actionSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                initPageData(position);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        actionSp.setSelection(0);
    }

    private void initPageData(int position) {
        PointCommand command = CommandRepository.getInstance(getApplication()).find(wifi.getWifiname(),position,wifi.getWifialias());
        if (command != null){
            setData(command);
        }else{
            setData(new PointCommand());
        }
    }

    private void setData(PointCommand command){
        autoLightSp.setSelection(command.getAutolight());
        shakeSp.setSelection(command.getShake());
        soundSp.setSelection(command.getSound());
        btSp.setSelection(command.getBt());
        soundlevelsp.setSelection(command.getSoundlevelsp());
        lightlevelsp.setSelection(command.getLightlevelsp());
        soundlevelSb.setProgress(command.getSoundlevel());
        lightlevelSb.setProgress(command.getLightlevel());
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()){
            case R.id.save_cm_bt:
                final int pos =  ((Spinner)findViewById(R.id.auto_light_sp)).getSelectedItemPosition();
                final int action =  ((Spinner)findViewById(R.id.action_sp)).getSelectedItemPosition();
                executor.execute(setCommandTask(pos, action));
                Toast.makeText(this, R.string.save_success,Toast.LENGTH_LONG).show();
                finish();
                break;
            case R.id.delete:
                WifiRepository.getInstance(getApplication()).delete(wifi.getWifiname());
                Toast.makeText(this, R.string.delete_success,Toast.LENGTH_LONG).show();
                finish();
                break;
                default:break;
        }
    }

    @NonNull
    private Runnable setCommandTask(int pos, int action) {
        return new Runnable() {
            @Override
            public void run() {
                boolean hasCommand = true;
                PointCommand command = CommandRepository.getInstance(getApplication()).find(wifi.getWifiname(),actionSp.getSelectedItemPosition(),wifi.getWifialias());
                if (command == null) {
                    command = new PointCommand();
                    hasCommand = false;
                }
                command.setAutolight(autoLightSp.getSelectedItemPosition());
                command.setSound(soundSp.getSelectedItemPosition());
                command.setShake(shakeSp.getSelectedItemPosition());
                command.setGps(0);
                command.setBt(btSp.getSelectedItemPosition());
                command.setWifissid(wifi.getWifiname());
                command.setWifialias(wifi.getWifialias());
                command.setAutolight(pos);
                command.setAction(action);
                command.setSound(soundSp.getSelectedItemPosition());
                command.setLightlevelsp(lightlevelsp.getSelectedItemPosition());
                command.setSoundlevelsp(soundlevelsp.getSelectedItemPosition());
                command.setSoundlevel(soundlevelSb.getProgress());
                command.setLightlevel(lightlevelSb.getProgress());
                if (!hasCommand) {
                    CommandRepository.getInstance(getApplication()).insert(command);
                }else{
                    CommandRepository.getInstance(getApplication()).update(command);
                }
            }
        };
    }
}
