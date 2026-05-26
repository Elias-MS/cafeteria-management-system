package com.cafeteria.mobile.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.cafeteria.mobile.model.MenuItem;
import java.util.List;

@Dao
public interface MenuDao {

    @Query("SELECT * FROM menu_table ORDER BY id ASC")
    List<MenuItem> getAllMenuItems();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<MenuItem> menuItems);

    @Query("DELETE FROM menu_table")
    void deleteAll();
}
