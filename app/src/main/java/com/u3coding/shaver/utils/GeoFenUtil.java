package com.u3coding.shaver.utils;

import android.content.Context;

import com.amap.api.fence.GeoFenceClient;
import com.amap.api.location.DPoint;
import com.u3coding.shaver.db.point.MyPoint;

import java.util.List;

import static com.amap.api.fence.GeoFenceClient.GEOFENCE_IN;
import static com.amap.api.fence.GeoFenceClient.GEOFENCE_OUT;
import static com.amap.api.fence.GeoFenceClient.GEOFENCE_STAYED;

public class GeoFenUtil {

    private static final String GEOFENCE_BROADCAST_ACTION = "com.u3coding.geofence.broadcast";
    private static GeoFenceClient mGeoFenceClient;
    private static float FEN_R = 100F;

    public static void init(Context context){
        mGeoFenceClient = new GeoFenceClient(context);
    }
    public static void addGeoFen(List<MyPoint> points){
        for (MyPoint point:points) {
            DPoint dPoint = new DPoint();
            dPoint.setLatitude(point.getLatitude());
            dPoint.setLongitude(point.getLongtitude());
            mGeoFenceClient.setActivateAction(GEOFENCE_OUT|GEOFENCE_IN|GEOFENCE_STAYED);
            mGeoFenceClient.addGeoFence(dPoint, FEN_R,point.getPointname());
            mGeoFenceClient.createPendingIntent(GEOFENCE_BROADCAST_ACTION);
        }
    }
}
