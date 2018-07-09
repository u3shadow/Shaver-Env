package com.u3coding.shaver.view;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Point;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.amap.api.fence.GeoFence;
import com.amap.api.fence.GeoFenceClient;
import com.amap.api.fence.GeoFenceListener;
import com.amap.api.location.AMapLocation;
import com.amap.api.location.AMapLocationClient;
import com.amap.api.location.AMapLocationClientOption;
import com.amap.api.location.AMapLocationListener;
import com.amap.api.location.DPoint;
import com.amap.api.maps2d.AMap;
import com.amap.api.maps2d.CameraUpdate;
import com.amap.api.maps2d.CameraUpdateFactory;
import com.amap.api.maps2d.MapView;
import com.amap.api.maps2d.model.BitmapDescriptorFactory;
import com.amap.api.maps2d.model.LatLng;
import com.amap.api.maps2d.model.Marker;
import com.amap.api.maps2d.model.MarkerOptions;
import com.amap.api.maps2d.model.MyLocationStyle;
import com.u3coding.shaver.R;
import com.u3coding.shaver.db.MyPoint;
import com.u3coding.shaver.db.PointRepository;

import java.util.List;

import static com.amap.api.fence.GeoFenceClient.GEOFENCE_OUT;

/**
 * @author 肖磊
 */
public class PicklocationActivity extends AppCompatActivity  implements AMapLocationListener,GeoFenceListener,View.OnClickListener{

    private static String GEOFENCE_BROADCAST_ACTION = "com.u3coding.geofence.broadcast";
    EditText editText;
     @Override
     public void onClick(View view) {
        String pointName = "test name";
         AlertDialog.Builder builder = new AlertDialog.Builder(this);
         final View layout = View.inflate(this, R.layout.location_layout,
                 null);
         builder.setTitle("请输入位置名称")
                 .setView(layout)
                 .setPositiveButton("保存", new DialogInterface.OnClickListener() {
                     @Override
                     public void onClick(DialogInterface dialog, int which) {
                         editText = layout.findViewById(R.id.name_et);
                         if (editText != null&&editText.getText() != null) {
                             String name = editText.getText().toString();
                             mytask task = new mytask(PicklocationActivity.this,name);
                             task.execute();
                         }else{
                             Toast.makeText(PicklocationActivity.this,"名称不能为空",Toast.LENGTH_LONG).show();
                         }
                     }
                 }).setNegativeButton("取消", new DialogInterface.OnClickListener() {
             @Override
             public void onClick(DialogInterface dialog, int which) {
                 dialog.dismiss();
             }
         }).show();
    }

   public AMapLocationClient mlocationClient;
   public AMapLocationClientOption mLocationOption;
   public AMap aMap;

    @Override
    public  void onLocationChanged(AMapLocation amapLocation) {
        if (amapLocation != null) {
            if (amapLocation.getErrorCode() == 0) {
                addMarkerInScreenCenter();
            } else {
                //显示错误信息ErrCode是错误码，errInfo是错误信息，详见错误码表。
                Log.e("AmapError", "location Error, ErrCode:"
                        + amapLocation.getErrorCode() + ", errInfo:"
                        + amapLocation.getErrorCode());
            }
        }
    }

     private Marker screenMarker;
     private void addMarkerInScreenCenter() {
        if (screenMarker == null) {
            screenMarker = aMap.addMarker(new MarkerOptions().zIndex(2F)
                    .icon(BitmapDescriptorFactory.fromResource(R.drawable.position)));
        }
        screenMarker.setAnchor(0.5f, 1.0f);
        LatLng latLng = aMap.getCameraPosition().target;
        Point screenPosition = aMap.getProjection().toScreenLocation(latLng);
        screenMarker.setPositionByPixels(screenPosition.x, screenPosition.y);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        initView(savedInstanceState);
        configLocationClient();
        configMap();
    }

    private void initView(Bundle savedInstanceState) {
        MapView mapView = findViewById(R.id.map);
        mapView.onCreate(savedInstanceState);
        aMap = mapView.getMap();

    }

    private void configLocationClient() {
        mlocationClient = new AMapLocationClient(this);
        mLocationOption = new AMapLocationClientOption();
        mlocationClient.setLocationListener(this);
        //设置定位模式为高精度模式，Battery_Saving为低功耗模式，Device_Sensors是仅设备模式
        mLocationOption.setLocationMode(AMapLocationClientOption.AMapLocationMode.Hight_Accuracy);
        mLocationOption.setInterval(2000);
        mlocationClient.setLocationOption(mLocationOption);
        mlocationClient.startLocation();
    }

    private void configMap() {
        CameraUpdate mCameraUpdate = CameraUpdateFactory.zoomTo(17F);
        aMap.animateCamera(mCameraUpdate);
        MyLocationStyle myLocationStyle;
        myLocationStyle = new MyLocationStyle();
        myLocationStyle.myLocationType(MyLocationStyle.LOCATION_TYPE_LOCATE);
        aMap.setMyLocationStyle(myLocationStyle);
        aMap.getUiSettings().setMyLocationButtonEnabled(true);
        aMap.setMyLocationEnabled(true);
    }



    private void addFence(DPoint point){
        //实例化地理围栏客户端
        GeoFenceClient mGeoFenceClient = new GeoFenceClient(getApplicationContext());
        //设置希望侦测的围栏触发行为，默认只侦测用户进入围栏的行为
        //public static final int GEOFENCE_IN 进入地理围栏
        //public static final int GEOFENCE_OUT 退出地理围栏
        //public static final int GEOFENCE_STAYED 停留在地理围栏内10分钟
        mGeoFenceClient.setActivateAction(GEOFENCE_OUT);
        mGeoFenceClient.setGeoFenceListener(this);
        point.setLatitude(screenMarker.getPosition().latitude);
        point.setLongitude(screenMarker.getPosition().longitude);
        mGeoFenceClient.addGeoFence(point,500F,"home");
        mGeoFenceClient.createPendingIntent(GEOFENCE_BROADCAST_ACTION);
    }

    @Override
    public void onGeoFenceCreateFinished(List<GeoFence> list, int i, String s) {
         if (s.equals(GeoFence.ADDGEOFENCE_SUCCESS)){
            Log.i("geofencescreate","success");
        }
    }

    class mytask extends AsyncTask<Void, Void, Void> {
         private String name;
         private Activity activity;
         private boolean duplicate = false;
         public mytask(Activity activity, String name){
             this.name= name;
             this.activity = activity;
         }

        @Override
        protected Void doInBackground(Void... voids) {
        PointRepository repository = PointRepository.getInstance();
        MyPoint point = new MyPoint();
        point.setPointname(name);
        point.setLatitude(screenMarker.getPosition().latitude);
        point.setLongtitude(screenMarker.getPosition().longitude);
        if(repository.find(name) > 0){
            duplicate = true;
        }
        if (!duplicate) {
            repository.insert(point);
            DPoint point1 = new DPoint();
            point1.setLatitude(point.getLatitude());
            point1.setLongitude(point.getLongtitude());
            addFence(point1);
        }
        return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            if (duplicate){
                Toast.makeText(activity,"名称重复，请换一个",Toast.LENGTH_LONG).show();
            }
        }
    }
}
