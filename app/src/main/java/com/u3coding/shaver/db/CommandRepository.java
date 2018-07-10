package com.u3coding.shaver.db;

import android.app.Application;

import java.util.List;

public class CommandRepository {

    private List<PointCommand> mAllCM;
    private PointCMDAO mPointCMDao;
    private static CommandRepository instance;

    public static CommandRepository getInstance(Application app){
        if (instance == null){
           instance = new CommandRepository(app);
        }
        return instance;
    }
   private CommandRepository(Application application) {
        PointRoomDatabase db = PointRoomDatabase.getDatabase(application);
        mPointCMDao = db.cmDao();
    }
    List<PointCommand> getCM() {
        return mPointCMDao.getAllCommand();
    }
    public void insert (PointCommand command) {
        mPointCMDao.insert(command);
    }
    public PointCommand find(String name,int action){
      return  mPointCMDao.find(name,action);
    }
    public void update(PointCommand command){
        mPointCMDao.update(command);
    }

}
