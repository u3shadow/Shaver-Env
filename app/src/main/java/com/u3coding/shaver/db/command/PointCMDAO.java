package com.u3coding.shaver.db.command;

import android.arch.persistence.room.Dao;
import android.arch.persistence.room.Insert;
import android.arch.persistence.room.Query;
import android.arch.persistence.room.Update;

import java.util.List;

@Dao
public interface PointCMDAO {
    @Insert
    void insert(PointCommand command);

    @Query("DELETE FROM point_command")
    void deleteAll();
    @Query("select * FROM point_command where pointname = :name and `action` = :action and wifiname = :wifiname")
    PointCommand find(String name,int action,String wifiname);
    @Query("SELECT * from point_command")
    List<PointCommand> getAllCommand();
    @Update
    public void update(PointCommand command);
}
