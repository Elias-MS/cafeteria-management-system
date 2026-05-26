package com.cafeteria.mobile.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.cafeteria.mobile.model.CachedStudent;

@Dao
public interface CachedStudentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrUpdate(CachedStudent student);

    @Query("SELECT * FROM cached_students WHERE studentId = :id LIMIT 1")
    CachedStudent findById(int id);

    @Query("DELETE FROM cached_students WHERE studentId = :id")
    void deleteById(int id);
}
