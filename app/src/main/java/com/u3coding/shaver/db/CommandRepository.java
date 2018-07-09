package com.u3coding.shaver.db;

import android.app.Application;

import java.util.List;

public class CommandRepository {

    private List<PointCommand> mAllCM;
    private PointCMDAO mPointCMDao;
    private static CommandRepository instance;
    private static Application app;
    public static void init(Application application){
        instance = new CommandRepository(application);
        app = application;
    }
    public static CommandRepository getInstance(){
        if (instance == null){
            Thread thread = new Thread(new Runnable() {
                @Override
                public void run() {
                    instance = new CommandRepository(app);
                }
            });
            thread.start();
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
