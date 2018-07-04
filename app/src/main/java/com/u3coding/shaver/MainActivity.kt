package com.u3coding.shaver

import android.app.Activity
import android.content.SharedPreferences
import android.os.AsyncTask
import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import android.util.Log
import android.view.View

import java.text.SimpleDateFormat
import java.util.*
import com.amap.api.maps2d.AMap
import com.amap.api.maps2d.CameraUpdateFactory
import com.amap.api.maps2d.MapView
import com.amap.api.fence.GeoFence
import com.amap.api.fence.GeoFenceClient
import com.amap.api.fence.GeoFenceClient.*
import com.amap.api.fence.GeoFenceListener
import com.amap.api.location.*
import com.amap.api.maps2d.model.*


class MainActivity : AppCompatActivity(),AMapLocationListener,GeoFenceListener,View.OnClickListener{

    val GEOFENCE_BROADCAST_ACTION = "com.u3coding.geofence.broadcast"
    override fun onClick(p0: View?) {
        addFence()
        var pointName = "test name";
        savePoint(pointName)
    }

    private lateinit var mRepository: PointRepository

    fun savePoint(pointName:String){
        var point = MyPoint();
        point.pointname = pointName;
        point.latitude = screenMarker!!.position.latitude
        point.longtitude = screenMarker!!.position.longitude
        mRepository.insert(point)
    }
    var mlocationClient: AMapLocationClient? = null
    var mLocationOption: AMapLocationClientOption? = null
    var aMap: AMap? = null

    override fun onLocationChanged(amapLocation: AMapLocation?) {
        if (amapLocation != null) {
            if (amapLocation.errorCode == 0) {
                //定位成功回调信息，设置相关消息
                amapLocation.locationType//获取当前定位结果来源，如网络定位结果，详见定位类型表
                amapLocation.latitude//获取纬度
                amapLocation.longitude//获取经度
                amapLocation.accuracy//获取精度信息
                val df = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                val date = Date(amapLocation.time)
                df.format(date)//定位时间
                addMarkerInScreenCenter()
            } else {
                //显示错误信息ErrCode是错误码，errInfo是错误信息，详见错误码表。
                Log.e("AmapError", "location Error, ErrCode:"
                        + amapLocation.errorCode + ", errInfo:"
                        + amapLocation.errorInfo)
            }
        }
    }

     var screenMarker: Marker? = null
     fun addMarkerInScreenCenter() {
        if (screenMarker == null) {
            screenMarker = aMap!!.addMarker(MarkerOptions().zIndex(2F)
                    .icon(BitmapDescriptorFactory.fromResource(R.drawable.position)));
        }
        screenMarker!!.setAnchor(0.5f, 1.0f);
        var latLng = aMap!!.getCameraPosition().target;
        var screenPosition = aMap!!.getProjection().toScreenLocation(latLng);
        screenMarker!!.setPositionByPixels(screenPosition.x, screenPosition.y);
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        initView(savedInstanceState)
        configLocationClient()
        configMap()
    }

    private fun initView(savedInstanceState: Bundle?) {
        val mapView = findViewById<View>(R.id.map) as MapView
        mapView.onCreate(savedInstanceState)
        aMap = mapView.map
    }

    private fun configLocationClient() {
        mlocationClient = AMapLocationClient(this);
        mLocationOption = AMapLocationClientOption();
        mlocationClient!!.setLocationListener(this);
        //设置定位模式为高精度模式，Battery_Saving为低功耗模式，Device_Sensors是仅设备模式
        mLocationOption!!.setLocationMode(AMapLocationClientOption.AMapLocationMode.Hight_Accuracy);
        mLocationOption!!.setInterval(2000)
        mlocationClient!!.setLocationOption(mLocationOption);
        mlocationClient!!.startLocation();
    }

    private fun configMap() {
        var mCameraUpdate = CameraUpdateFactory.zoomTo(17F)
        aMap!!.animateCamera(mCameraUpdate)
        val myLocationStyle: MyLocationStyle
        myLocationStyle = MyLocationStyle()
        myLocationStyle.myLocationType(MyLocationStyle.LOCATION_TYPE_LOCATE)
        aMap!!.setMyLocationStyle(myLocationStyle)
        aMap!!.getUiSettings().setMyLocationButtonEnabled(true);
        aMap!!.setMyLocationEnabled(true)
    }


    override fun onGeoFenceCreateFinished(p0: MutableList<GeoFence>?, p1: Int, p2: String?) {
        if (p1 == GeoFence.ADDGEOFENCE_SUCCESS){
            Log.i("geofencescreate","success")
        }
    }

    fun addFence(){
        //实例化地理围栏客户端
        var mGeoFenceClient =GeoFenceClient(getApplicationContext());
        //设置希望侦测的围栏触发行为，默认只侦测用户进入围栏的行为
        //public static final int GEOFENCE_IN 进入地理围栏
        //public static final int GEOFENCE_OUT 退出地理围栏
        //public static final int GEOFENCE_STAYED 停留在地理围栏内10分钟
        mGeoFenceClient.setActivateAction(GEOFENCE_OUT)
        mGeoFenceClient.setGeoFenceListener(this)
        var point = DPoint()
        point.latitude=screenMarker!!.position.latitude
        point.longitude=screenMarker!!.position.longitude
        mGeoFenceClient.addGeoFence(point,500F,"home");
        mGeoFenceClient.createPendingIntent(GEOFENCE_BROADCAST_ACTION);
    }
    class mytask: AsyncTask<Activity, Void, void>() {
        constructor(){

        }
        override fun doInBackground(vararg params: ?): {

          var  mRepository = PointRepository(application)
                    var point = MyPoint();
        point.pointname = pointName;
        point.latitude = screenMarker!!.position.latitude
        point.longtitude = screenMarker!!.position.longitude
        mRepository.insert(point)
        }

    }

}
