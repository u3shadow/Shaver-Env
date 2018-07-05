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
        new insertAsyncTask(mPointDao).execute(myPoint);
    }

    private static class insertAsyncTask extends AsyncTask<MyPoint, Void, Void> {

        private PointDAO mAsyncTaskDao;

        insertAsyncTask(PointDAO dao) {
            mAsyncTaskDao = dao;
        }

        @Override
        protected Void doInBackground(final MyPoint... params) {
            mAsyncTaskDao.insert(params[0]);
            return null;
        }
    }
}
