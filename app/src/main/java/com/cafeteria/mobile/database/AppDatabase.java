package com.cafeteria.mobile.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.cafeteria.mobile.model.Announcement;
import com.cafeteria.mobile.model.CachedStudent;
import com.cafeteria.mobile.model.MealRecord;
import com.cafeteria.mobile.model.MenuItem;

@Database(
    entities = {MenuItem.class, Announcement.class, MealRecord.class, CachedStudent.class},
    version = 4,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;

    public abstract MenuDao menuDao();
    public abstract AnnouncementDao announcementDao();
    public abstract MealRecordDao mealRecordDao();
    public abstract CachedStudentDao cachedStudentDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "cafeteria_database")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}
