package com.u3coding.shaver;

import android.app.Application;
import android.content.Context;
import android.os.AsyncTask;

import java.util.List;

public class PointRepository {

    private List<MyPoint> mAllMyPoints;
    private PointDAO mPointDao;
    private static PointRepository instance;
    private static Application app;
    public static void init(Application application){
        instance = new PointRepository(application);
        app = application;
    }
    public static PointRepository getInstance(){
        if (instance == null){
            Thread thread = new Thread(new Runnable() {
                @Override
                public void run() {
                    instance = new PointRepository(app);
                }
            });
            thread.start();
        }
        return instance;
    }
   private  PointRepository(Application application) {
        PointRoomDatabase db = PointRoomDatabase.getDatabase(application);
        mPointDao = db.PointDao();
    }
    List<MyPoint> getAllPoints() {
        return mPointDao.getAllPoints();
    }
    public void insert (MyPoint myPoint) {
        mPointDao.insert(myPoint);
    }
    public int find(String name){
      return  mPointDao.find(name);
    }

}
