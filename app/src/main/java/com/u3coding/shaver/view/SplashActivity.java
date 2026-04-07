package com.u3coding.shaver.view;

import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.support.v4.view.PagerAdapter;
import android.support.v4.view.ViewPager;
import android.support.v7.app.AppCompatActivity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.u3coding.shaver.R;
import com.u3coding.shaver.ServiceStater;
import com.u3coding.shaver.service.ChangeConfigService;

import java.util.ArrayList;
import java.util.List;

import static com.u3coding.shaver.service.ChangeConfigService.WIFI_NAME;
import static com.u3coding.shaver.service.ChangeConfigService.WIFI_STATE;

public class SplashActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String APP_STATE_PREFS = "app_state";
    private static final String KEY_SPLASH_DONE = "splash_done";

    private ViewPager pager;
    private TextView pageIndicator;
    private Button actionButton;
    private final List<SplashCard> cards = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        pager = findViewById(R.id.splash_pager);
        pageIndicator = findViewById(R.id.splash_page_indicator);
        actionButton = findViewById(R.id.splash_action_button);
        actionButton.setOnClickListener(this);
        initCards();
        setupPager();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (shouldSkipSplash()) {
            sendCommand();
            return;
        }
        updatePageIndicator(pager.getCurrentItem());
        updateActionButton();
    }

    @Override
    public void onClick(View v) {
        if (!isLastPage()) {
            pager.setCurrentItem(pager.getCurrentItem() + 1, true);
            return;
        }
        if (hasRequiredPermissions()) {
            markSplashDone();
            sendCommand();
        } else {
            openNextPermissionPage();
        }
    }

    private void initCards() {
        cards.clear();
        cards.add(new SplashCard(R.string.splash_card_wifi_title, R.string.splash_card_wifi_desc, R.drawable.ic_splash_wifi));
        cards.add(new SplashCard(R.string.splash_card_apply_title, R.string.splash_card_apply_desc, R.drawable.ic_splash_apply));
        cards.add(new SplashCard(R.string.splash_card_permission_title, R.string.splash_card_permission_desc, R.drawable.ic_splash_permission));
    }

    private void setupPager() {
        pager.setAdapter(new SplashCardAdapter());
        pager.addOnPageChangeListener(new ViewPager.SimpleOnPageChangeListener() {
            @Override
            public void onPageSelected(int position) {
                updatePageIndicator(position);
                updateActionButton();
            }
        });
        updatePageIndicator(0);
        updateActionButton();
    }

    private boolean shouldSkipSplash() {
        return isSplashDone() && hasRequiredPermissions();
    }

    private boolean isSplashDone() {
        SharedPreferences preferences = getSharedPreferences(APP_STATE_PREFS, MODE_PRIVATE);
        return preferences.getBoolean(KEY_SPLASH_DONE, false);
    }

    private void markSplashDone() {
        SharedPreferences preferences = getSharedPreferences(APP_STATE_PREFS, MODE_PRIVATE);
        preferences.edit().putBoolean(KEY_SPLASH_DONE, true).apply();
    }

    private boolean hasRequiredPermissions() {
        boolean canWriteSystem = Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.System.canWrite(this);
        if (!canWriteSystem) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            NotificationManager notificationManager =
                    (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            return notificationManager != null && notificationManager.isNotificationPolicyAccessGranted();
        }
        return true;
    }

    private void openNextPermissionPage() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.System.canWrite(this)) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
            intent.setData(Uri.parse("package:" + getPackageName()));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            NotificationManager notificationManager =
                    (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (notificationManager != null && !notificationManager.isNotificationPolicyAccessGranted()) {
                Intent intent = new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
                startActivity(intent);
            }
        }
    }

    private boolean isLastPage() {
        return pager.getCurrentItem() == cards.size() - 1;
    }

    private void updateActionButton() {
        if (!isLastPage()) {
            actionButton.setText(R.string.splash_next);
            return;
        }
        actionButton.setText(hasRequiredPermissions() ? R.string.splash_complete : R.string.splash_grant_permission);
    }

    private void updatePageIndicator(int position) {
        pageIndicator.setText(getString(R.string.splash_page_indicator, position + 1, cards.size()));
    }

    private void sendCommand() {
        if (!isWifi()) {
            disconnectWifiCommand();
        } else {
            connectWifiCommand();
        }
        startActivity(new Intent(this, PointListActivity.class));
        finish();
    }

    private void connectWifiCommand() {
        Intent mIntent = new Intent(this, ChangeConfigService.class);
        mIntent.putExtra(WIFI_STATE, 0);
        WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        WifiInfo wifiInfo = wifiManager.getConnectionInfo();
        mIntent.putExtra(WIFI_NAME, wifiInfo.getSSID());
        ServiceStater.getInstance().startService(this, mIntent);
    }

    private void disconnectWifiCommand() {
        Intent mIntent = new Intent(this, ChangeConfigService.class);
        mIntent.putExtra(WIFI_STATE, 1);
        ServiceStater.getInstance().startService(this, mIntent);
    }

    public boolean isWifi() {
        ConnectivityManager connectivityManager =
                (ConnectivityManager) this.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo wifiNetworkInfo = connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
        return wifiNetworkInfo != null && wifiNetworkInfo.isConnected();
    }

    private static class SplashCard {
        private final int titleRes;
        private final int descRes;
        private final int iconRes;

        private SplashCard(int titleRes, int descRes, int iconRes) {
            this.titleRes = titleRes;
            this.descRes = descRes;
            this.iconRes = iconRes;
        }
    }

    private class SplashCardAdapter extends PagerAdapter {

        @Override
        public int getCount() {
            return cards.size();
        }

        @Override
        public boolean isViewFromObject(View view, Object object) {
            return view == object;
        }

        @Override
        public Object instantiateItem(ViewGroup container, int position) {
            View view = LayoutInflater.from(SplashActivity.this)
                    .inflate(R.layout.item_splash_card, container, false);
            ImageView icon = view.findViewById(R.id.splash_card_icon);
            TextView title = view.findViewById(R.id.splash_card_title);
            TextView desc = view.findViewById(R.id.splash_card_desc);
            SplashCard card = cards.get(position);
            icon.setImageResource(card.iconRes);
            title.setText(card.titleRes);
            desc.setText(card.descRes);
            container.addView(view);
            return view;
        }

        @Override
        public void destroyItem(ViewGroup container, int position, Object object) {
            container.removeView((View) object);
        }
    }
}
