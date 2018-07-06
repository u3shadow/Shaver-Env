package com.u3coding.shaver;

import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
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
        name.setText(point.getPointname());
        lati.setText(point.getLatitude()+"");
        longti.setText(point.getLongtitude()+"");
    }
}
