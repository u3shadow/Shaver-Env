package com.u3coding.shaver;

import android.content.Intent;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;


public class SelectPointActivity extends AppCompatActivity implements MyPointFragment.OnListFragmentInteractionListener,View.OnClickListener{

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_point);
        PointRepository.init(getApplication());
    }

    @Override
    public void onListFragmentInteraction(MyPoint item) {

    }

    @Override
    public void onClick(View v) {
        switch (v.getId()){
            case R.id.add_bt:
                Intent mIntent = new Intent(this,MainActivity.class);
                startActivity(mIntent);
                break;
        }
    }
}
