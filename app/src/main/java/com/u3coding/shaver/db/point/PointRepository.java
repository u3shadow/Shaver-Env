package com.u3coding.shaver.db.point;

import android.app.Application;

import com.u3coding.shaver.db.PointRoomDatabase;

import java.util.List;

public class PointRepository {

    private List<MyPoint> mAllMyPoints;
    private PointDAO mPointDao;
    private static PointRepository instance;

    public static PointRepository getInstance(final Application application){
        if (instance == null){
        instance = new PointRepository(application);
        }
        return instance;
    }
   private  PointRepository(Application application) {
        PointRoomDatabase db = PointRoomDatabase.getDatabase(application);
        mPointDao = db.PointDao();
    }
    public List<MyPoint> getAllPoints() {
        return mPointDao.getAllPoints();
    }
    public void insert (MyPoint myPoint) {
        mPointDao.insert(myPoint);
    }
    public int find(String name){
      return  mPointDao.find(name);
    }

}
