package com.cafeteria.mobile.data;

import android.content.Context;
import com.cafeteria.mobile.api.RetrofitClient;
import com.cafeteria.mobile.database.AppDatabase;
import com.cafeteria.mobile.database.AnnouncementDao;
import com.cafeteria.mobile.database.MealRecordDao;
import com.cafeteria.mobile.database.MenuDao;
import com.cafeteria.mobile.model.*;
import java.util.*;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CafeteriaRepository {
    private AppDatabase db;
    private MenuDao menuDao;
    private AnnouncementDao announcementDao;
    private MealRecordDao mealRecordDao;

    public CafeteriaRepository(Context context) {
        db = AppDatabase.getInstance(context);
        menuDao = db.menuDao();
        announcementDao = db.announcementDao();
        mealRecordDao = db.mealRecordDao();
    }

    // SYNC ANNOUNCEMENTS
    public void syncAnnouncements(SyncCallback<List<Announcement>> callback) {
        RetrofitClient.getApiService().getMessages("json").enqueue(new Callback<List<Map<String, String>>>() {
            @Override
            public void onResponse(Call<List<Map<String, String>>> call, Response<List<Map<String, String>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    new Thread(() -> {
                        List<Announcement> list = new ArrayList<>();
                        for (Map<String, String> m : response.body()) {
                            list.add(new Announcement(m.get("title"), m.get("body"), m.get("date")));
                        }
                        announcementDao.deleteAll();
                        announcementDao.insertAll(list);
                        callback.onDataReady(list);
                    }).start();
                } else { loadOfflineAnnouncements(callback); }
            }

            @Override
            public void onFailure(Call<List<Map<String, String>>> call, Throwable t) {
                loadOfflineAnnouncements(callback);
            }
        });
    }

    private void loadOfflineAnnouncements(SyncCallback<List<Announcement>> callback) {
        new Thread(() -> {
            callback.onDataReady(announcementDao.getAllAnnouncements());
        }).start();
    }

    // SYNC MEAL HISTORY
    public void syncMealHistory(String studentId, SyncCallback<List<MealRecord>> callback) {
        RetrofitClient.getApiService().getMealHistory(studentId).enqueue(new Callback<List<Map<String, String>>>() {
            @Override
            public void onResponse(Call<List<Map<String, String>>> call, Response<List<Map<String, String>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    new Thread(() -> {
                        List<MealRecord> list = new ArrayList<>();
                        for (Map<String, String> m : response.body()) {
                            list.add(new MealRecord(m.get("meal"), m.get("date")));
                        }
                        mealRecordDao.deleteAll();
                        mealRecordDao.insertAll(list);
                        callback.onDataReady(list);
                    }).start();
                } else { loadOfflineHistory(callback); }
            }

            @Override
            public void onFailure(Call<List<Map<String, String>>> call, Throwable t) {
                loadOfflineHistory(callback);
            }
        });
    }

    private void loadOfflineHistory(SyncCallback<List<MealRecord>> callback) {
        new Thread(() -> {
            callback.onDataReady(mealRecordDao.getAllRecords());
        }).start();
    }

    public interface SyncCallback<T> {
        void onDataReady(T data);
    }
}
