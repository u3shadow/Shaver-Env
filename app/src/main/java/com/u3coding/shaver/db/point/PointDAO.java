package com.u3coding.shaver.db.point;

import android.arch.persistence.room.Dao;
import android.arch.persistence.room.Insert;
import android.arch.persistence.room.Query;

import java.util.List;

@Dao
public interface PointDAO {
    @Insert
    void insert(MyPoint myPoint);

    @Query("DELETE FROM point_table")
    void deleteAll();

    @Query("select count(*) FROM point_table where pointname = :name")
    int find(String name);
    @Query("SELECT * from point_table ORDER BY pointname ASC")
    List<MyPoint> getAllPoints();
}
