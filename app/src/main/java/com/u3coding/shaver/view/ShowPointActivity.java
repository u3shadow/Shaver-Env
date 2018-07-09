package com.u3coding.shaver.view;

import android.content.Intent;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;

import com.u3coding.shaver.R;
import com.u3coding.shaver.db.MyPoint;
import com.u3coding.shaver.db.PointRepository;


public class ShowPointActivity extends AppCompatActivity implements MyPointFragment.OnListFragmentInteractionListener,View.OnClickListener{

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
                Intent mIntent = new Intent(this,PicklocationActivity.class);
                startActivity(mIntent);
                break;
        }
    }
}
