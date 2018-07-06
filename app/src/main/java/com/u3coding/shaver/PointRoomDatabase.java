package com.u3coding.shaver;

import android.arch.persistence.room.Database;
import android.arch.persistence.room.Room;
import android.arch.persistence.room.RoomDatabase;
import android.content.Context;

@Database(entities = {MyPoint.class}, version = 1,exportSchema = true)
public abstract class PointRoomDatabase extends RoomDatabase{
    public abstract PointDAO PointDao();

    private static PointRoomDatabase INSTANCE;


    static PointRoomDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (PointRoomDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            PointRoomDatabase.class, "point_database")
                            .allowMainThreadQueries()
                            .build();

                }
            }
        }
        return INSTANCE;
    }
}
