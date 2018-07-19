package com.u3coding.shaver.db;

import android.arch.persistence.db.SupportSQLiteDatabase;
import android.arch.persistence.room.Database;
import android.arch.persistence.room.Room;
import android.arch.persistence.room.RoomDatabase;
import android.arch.persistence.room.migration.Migration;
import android.content.Context;

import com.u3coding.shaver.db.command.PointCMDAO;
import com.u3coding.shaver.db.command.PointCommand;
import com.u3coding.shaver.db.point.MyPoint;
import com.u3coding.shaver.db.point.PointDAO;
import com.u3coding.shaver.db.wifi.Wifi;
import com.u3coding.shaver.db.wifi.WifiDAO;

@Database(entities = {MyPoint.class,PointCommand.class, Wifi.class}, version = 1,exportSchema = false)
public abstract class PointRoomDatabase extends RoomDatabase{
    public abstract PointDAO PointDao();
    public abstract PointCMDAO cmDao();
    public abstract WifiDAO wifiDAO();
    private static PointRoomDatabase INSTANCE;

    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            // Since we didn't alter the table, there's nothing else to do here.
        }
    };
    public static PointRoomDatabase getDatabase(final Context context) {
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
