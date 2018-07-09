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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_config_point);
        point = (MyPoint) getIntent().getExtras().getSerializable("point");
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
        CommandRepository.init(getApplication());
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
                 PointCommand command = new PointCommand();
                    command.setPointname(point.getPointname());
               command.setAutolight(pos);
               command.setAction(action);
                       CommandRepository.getInstance().insert(command);
                   }
               });
               thread.start();
               break;
        }
    }
}
