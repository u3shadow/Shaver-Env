package com.u3coding.shaver;

import android.app.Application;
import android.content.Context;
import android.os.AsyncTask;

import java.util.List;

public class PointRepository {

    private List<MyPoint> mAllMyPoints;
    private PointDAO mPointDao;

    PointRepository(Application application) {
        PointRoomDatabase db = PointRoomDatabase.getDatabase(application);
        mPointDao = db.PointDao();
        mAllMyPoints = mPointDao.getAllPoints();
    }

    List<MyPoint> getAllPoints() {
        return mAllMyPoints;
    }


    public void insert (MyPoint myPoint) {
        mPointDao.insert(myPoint);
    }
    public int find(String name){
      return  mPointDao.find(name);
    }

}
