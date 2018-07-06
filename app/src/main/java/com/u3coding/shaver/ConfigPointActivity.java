package com.u3coding.shaver;

import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Spinner;
import android.widget.TextView;

public class ConfigPointActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_config_point);
        MyPoint point = (MyPoint) getIntent().getExtras().getSerializable("point");
        TextView name =  findViewById(R.id.name);
        TextView lati =  findViewById(R.id.latitu);
        TextView longti =  findViewById(R.id.longtitu);
        Spinner spinner = findViewById(R.id.location_sp);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        name.setText(point.getPointname());
        lati.setText("纬度:"+point.getLatitude());
        longti.setText("经度"+point.getLongtitude());
    }
}
