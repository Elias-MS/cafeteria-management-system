package com.cafeteria.mobile.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.cafeteria.mobile.model.Announcement;
import java.util.List;

@Dao
public interface AnnouncementDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Announcement> announcements);

    @Query("SELECT * FROM announcements ORDER BY id DESC")
    List<Announcement> getAllAnnouncements();

    @Query("DELETE FROM announcements")
    void deleteAll();
}
