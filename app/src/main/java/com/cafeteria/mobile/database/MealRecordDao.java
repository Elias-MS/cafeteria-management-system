package com.cafeteria.mobile.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.cafeteria.mobile.model.MealRecord;
import java.util.List;

@Dao
public interface MealRecordDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<MealRecord> records);

    @Query("SELECT * FROM meal_records ORDER BY date DESC")
    List<MealRecord> getAllRecords();

    @Query("DELETE FROM meal_records")
    void deleteAll();
}
