package com.u3coding.shaver.view;

import android.graphics.Color;
import android.os.Bundle;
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
import com.u3coding.shaver.service.ManualApplyCoordinator;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class ConfigWifiActivity extends AppCompatActivity implements View.OnClickListener{

    private Wifi wifi;
    private Spinner actionSp;
    private SeekBar soundlevelSb,lightlevelSb;
    private Button save,delete;
    private Button autoLightCloseBt, autoLightOpenBt;
    private Button shakeCloseBt, shakeOpenBt;
    private Button btCloseBt, btOpenBt;
    private Button soundCloseBt, soundOpenBt;
    private Button lightKeepBt, lightConfigBt;
    private Button soundKeepBt, soundConfigBt;
    private TextView name;
    private int autoLightState = 0;
    private int shakeState = 0;
    private int btState = 0;
    private int soundState = 0;
    private int lightLevelMode = 0;
    private int soundLevelMode = 0;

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
        autoLightCloseBt = findViewById(R.id.auto_light_close_bt);
        autoLightOpenBt = findViewById(R.id.auto_light_open_bt);
        shakeCloseBt = findViewById(R.id.shake_close_bt);
        shakeOpenBt = findViewById(R.id.shake_open_bt);
        btCloseBt = findViewById(R.id.blueteeth_close_bt);
        btOpenBt = findViewById(R.id.blueteeth_open_bt);
        soundCloseBt = findViewById(R.id.sound_close_bt);
        soundOpenBt = findViewById(R.id.sound_open_bt);
        lightKeepBt = findViewById(R.id.light_level_keep_bt);
        lightConfigBt = findViewById(R.id.light_level_config_bt);
        soundKeepBt = findViewById(R.id.sound_level_keep_bt);
        soundConfigBt = findViewById(R.id.sound_level_config_bt);
        soundlevelSb = findViewById(R.id.sound_level_sb);
        lightlevelSb = findViewById(R.id.light_level_sb);
        save = findViewById(R.id.save_cm_bt);
        delete = findViewById(R.id.delete);
        name.setText(wifi.getWifialias());
        save.setOnClickListener(this);
        delete.setOnClickListener(this);
        autoLightCloseBt.setOnClickListener(this);
        autoLightOpenBt.setOnClickListener(this);
        shakeCloseBt.setOnClickListener(this);
        shakeOpenBt.setOnClickListener(this);
        btCloseBt.setOnClickListener(this);
        btOpenBt.setOnClickListener(this);
        soundCloseBt.setOnClickListener(this);
        soundOpenBt.setOnClickListener(this);
        lightKeepBt.setOnClickListener(this);
        lightConfigBt.setOnClickListener(this);
        soundKeepBt.setOnClickListener(this);
        soundConfigBt.setOnClickListener(this);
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
        autoLightState = command.getAutolight();
        shakeState = command.getShake();
        soundState = command.getSound();
        btState = command.getBt();
        soundLevelMode = command.getSoundlevelsp();
        lightLevelMode = command.getLightlevelsp();
        soundlevelSb.setProgress(safeProgress(command.getSoundlevel()));
        lightlevelSb.setProgress(safeProgress(command.getLightlevel()));
        refreshOptionButtons();
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()){
            case R.id.save_cm_bt:
                final int action =  ((Spinner)findViewById(R.id.action_sp)).getSelectedItemPosition();
                executor.execute(new Runnable() {
                    @Override
                    public void run() {
                        persistCommand(action);
                        ManualApplyCoordinator.triggerAsync(getApplicationContext());
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(ConfigWifiActivity.this, R.string.save_success, Toast.LENGTH_LONG).show();
                                finish();
                            }
                        });
                    }
                });
                break;
            case R.id.delete:
                WifiRepository.getInstance(getApplication()).delete(wifi.getWifiname());
                Toast.makeText(this, R.string.delete_success,Toast.LENGTH_LONG).show();
                finish();
                break;
            case R.id.auto_light_close_bt:
                autoLightState = toggleTriState(autoLightState, 1);
                refreshOptionButtons();
                break;
            case R.id.auto_light_open_bt:
                autoLightState = toggleTriState(autoLightState, 2);
                refreshOptionButtons();
                break;
            case R.id.shake_close_bt:
                shakeState = toggleTriState(shakeState, 1);
                refreshOptionButtons();
                break;
            case R.id.shake_open_bt:
                shakeState = toggleTriState(shakeState, 2);
                refreshOptionButtons();
                break;
            case R.id.blueteeth_close_bt:
                btState = toggleTriState(btState, 1);
                refreshOptionButtons();
                break;
            case R.id.blueteeth_open_bt:
                btState = toggleTriState(btState, 2);
                refreshOptionButtons();
                break;
            case R.id.sound_close_bt:
                soundState = toggleTriState(soundState, 1);
                refreshOptionButtons();
                break;
            case R.id.sound_open_bt:
                soundState = toggleTriState(soundState, 2);
                refreshOptionButtons();
                break;
            case R.id.light_level_keep_bt:
                lightLevelMode = 0;
                refreshOptionButtons();
                break;
            case R.id.light_level_config_bt:
                lightLevelMode = 1;
                refreshOptionButtons();
                break;
            case R.id.sound_level_keep_bt:
                soundLevelMode = 0;
                refreshOptionButtons();
                break;
            case R.id.sound_level_config_bt:
                soundLevelMode = 1;
                refreshOptionButtons();
                break;
                default:break;
        }
    }

    private void persistCommand(int action) {
        boolean hasCommand = true;
        PointCommand command = CommandRepository.getInstance(getApplication()).find(wifi.getWifiname(),action,wifi.getWifialias());
        if (command == null) {
            command = new PointCommand();
            hasCommand = false;
        }
        command.setAutolight(autoLightState);
        command.setSound(soundState);
        command.setShake(shakeState);
        command.setGps(0);
        command.setBt(btState);
        command.setWifissid(wifi.getWifiname());
        command.setWifialias(wifi.getWifialias());
        command.setAction(action);
        command.setSound(soundState);
        command.setLightlevelsp(lightLevelMode);
        command.setSoundlevelsp(soundLevelMode);
        command.setSoundlevel(soundlevelSb.getProgress());
        command.setLightlevel(lightlevelSb.getProgress());
        if (!hasCommand) {
            CommandRepository.getInstance(getApplication()).insert(command);
        }else{
            CommandRepository.getInstance(getApplication()).update(command);
        }
    }

    private int toggleTriState(int current, int target) {
        return current == target ? 0 : target;
    }

    private void refreshOptionButtons() {
        applyTriStateButtons(autoLightCloseBt, autoLightOpenBt, autoLightState);
        applyTriStateButtons(shakeCloseBt, shakeOpenBt, shakeState);
        applyTriStateButtons(btCloseBt, btOpenBt, btState);
        applyTriStateButtons(soundCloseBt, soundOpenBt, soundState);
        applyBinaryButtons(lightKeepBt, lightConfigBt, lightLevelMode);
        applyBinaryButtons(soundKeepBt, soundConfigBt, soundLevelMode);
        applySeekState();
    }

    private void applySeekState() {
        boolean lightEnabled = lightLevelMode == 1;
        boolean soundEnabled = soundLevelMode == 1;
        lightlevelSb.setEnabled(lightEnabled);
        soundlevelSb.setEnabled(soundEnabled);
        lightlevelSb.setAlpha(lightEnabled ? 1f : 0.45f);
        soundlevelSb.setAlpha(soundEnabled ? 1f : 0.45f);
    }

    private void applyTriStateButtons(Button closeBt, Button openBt, int state) {
        applyButtonStyle(closeBt, state == 1);
        applyButtonStyle(openBt, state == 2);
    }

    private void applyBinaryButtons(Button keepBt, Button configBt, int mode) {
        applyButtonStyle(keepBt, mode == 0);
        applyButtonStyle(configBt, mode == 1);
    }

    private void applyButtonStyle(Button button, boolean selected) {
        button.setBackgroundResource(selected ? R.drawable.bg_option_button_active : R.drawable.bg_option_button_inactive);
        button.setTextColor(selected ? Color.WHITE : Color.parseColor("#1F4D42"));
    }

    private int safeProgress(int value) {
        return value <= 0 ? 50 : value;
    }
}
