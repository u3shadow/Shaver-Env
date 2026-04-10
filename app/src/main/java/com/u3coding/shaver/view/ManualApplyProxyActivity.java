package com.u3coding.shaver.view;

import android.app.Activity;
import android.os.Bundle;

import com.u3coding.shaver.service.ManualApplyCoordinator;

public class ManualApplyProxyActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ManualApplyCoordinator.triggerAsync(getApplicationContext());
        finish();
        overridePendingTransition(0, 0);
    }
}
