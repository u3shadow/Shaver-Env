package com.u3coding.shaver.db;

import android.arch.persistence.room.Dao;
import android.arch.persistence.room.Insert;
import android.arch.persistence.room.Query;

import java.util.List;

@Dao
public interface PointCMDAO {
    @Insert
    void insert(PointCommand command);

    @Query("DELETE FROM point_command")
    void deleteAll();
    @Query("select count(*) FROM point_command where pointname = :name")
    int find(String name);
    @Query("SELECT * from point_command")
    List<PointCommand> getAllCommand();
}
